using Microsoft.AspNetCore.Mvc;
using Npgsql;
using RabbitMQ.Client;
using System.Diagnostics;
using System.Text;
using System.Collections.Concurrent;

var builder = WebApplication.CreateBuilder(args);

// Оптимизация Kestrel для высокой нагрузки
builder.WebHost.ConfigureKestrel(options =>
{
    options.Limits.MaxConcurrentConnections = 1000;
    options.Limits.MaxConcurrentUpgradedConnections = 1000;
});

// Настройка сервисов
builder.Services.AddHttpClient("MockApi", client => {
    client.Timeout = TimeSpan.FromSeconds(10);
});

var app = builder.Build();

var httpClientFactory = app.Services.GetRequiredService<IHttpClientFactory>();
var mockApiPort = Environment.GetEnvironmentVariable("MOCK_API_PORT") ?? "8080";
var dbHost = Environment.GetEnvironmentVariable("DB_HOST") ?? "postgres";
var dbUser = Environment.GetEnvironmentVariable("POSTGRES_USER") ?? "user";
var dbPass = Environment.GetEnvironmentVariable("POSTGRES_PASSWORD") ?? "password";
var dbName = Environment.GetEnvironmentVariable("POSTGRES_DB") ?? "hiload_db";

// Connection string с пулом соединений
var dbConnString = $"Host={dbHost};Username={dbUser};Password={dbPass};Database={dbName};Pooling=true;Maximum Pool Size=50;";

var rabbitHost = Environment.GetEnvironmentVariable("RABBITMQ_HOST") ?? "rabbitmq";
var rabbitUser = Environment.GetEnvironmentVariable("RABBITMQ_USER") ?? "user";
var rabbitPass = Environment.GetEnvironmentVariable("RABBITMQ_PASSWORD") ?? "password";

// RabbitMQ persistent connection
var factory = new ConnectionFactory { 
    HostName = rabbitHost, 
    UserName = rabbitUser, 
    Password = rabbitPass,
    AutomaticRecoveryEnabled = true
};
var connection = await factory.CreateConnectionAsync();
var channel = await connection.CreateChannelAsync();
await channel.QueueDeclareAsync(queue: "test_queue", durable: true, exclusive: false, autoDelete: false, arguments: null);

app.MapGet("/execute", async () =>
{
    var sw = Stopwatch.StartNew();
    var startTime = DateTime.UtcNow;

    // 1. HTTP Request (используем HttpClientFactory)
    try {
        var client = httpClientFactory.CreateClient("MockApi");
        await client.GetAsync($"http://mock-api:{mockApiPort}/slow-rpc?delay=2000");
    } catch { }

    // 2. Database
    try {
        using var conn = new NpgsqlConnection(dbConnString);
        await conn.OpenAsync();
        using var cmd = new NpgsqlCommand("INSERT INTO logs (message, created_at) VALUES (@m, @d)", conn);
        cmd.Parameters.AddWithValue("m", "ASP.NET Core request");
        cmd.Parameters.AddWithValue("d", DateTime.UtcNow);
        await cmd.ExecuteNonQueryAsync();
    } catch { }

    // 3. RabbitMQ
    try {
        var body = Encoding.UTF8.GetBytes("Hello from ASP.NET Core");
        await channel.BasicPublishAsync(exchange: string.Empty, routingKey: "test_queue", body: body);
    } catch { }

    // 4. File (Асинхронно)
    try {
        if (!Directory.Exists("logs")) Directory.CreateDirectory("logs");
        await File.AppendAllTextAsync("logs/app.log", $"{DateTime.UtcNow:O}\n");
    } catch { }

    sw.Stop();
    var endTime = DateTime.UtcNow;

    return Results.Json(new
    {
        status = "ok",
        source = "asp-net-10",
        start_time = startTime.ToString("O"),
        end_time = endTime.ToString("O"),
        duration_ms = sw.ElapsedMilliseconds
    });
});

app.Run();
