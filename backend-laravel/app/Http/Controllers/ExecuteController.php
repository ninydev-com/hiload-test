<?php

namespace App\Http\Controllers;

use Illuminate\Http\Request;
use Illuminate\Routing\Controller;
use Illuminate\Support\Facades\Http;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Log;

class ExecuteController extends Controller
{
    /**
     * @OA\Get(
     *     path="/execute",
     *     summary="Execute load test scenario",
     *     @OA\Response(
     *         response=200,
     *         description="Successful operation",
     *         @OA\JsonContent(
     *             @OA\Property(property="status", type="string", example="ok"),
     *             @OA\Property(property="source", type="string", example="laravel-octane"),
     *             @OA\Property(property="start_time", type="string", example="2025-12-22 12:00:00.123"),
     *             @OA\Property(property="end_time", type="string", example="2025-12-22 12:00:02.123"),
     *             @OA\Property(property="duration_ms", type="integer", example=2005)
     *         )
     *     )
     * )
     */
    public function execute(Request $request)
    {
        $startTime = microtime(true);
        $startDateTime = \DateTime::createFromFormat('U.u', sprintf('%.6F', $startTime));
        $mockApiPort = config('app.mock_api_port');

        // 1. HTTP Request to Mock API
        try {
            Http::get("http://mock-api:{$mockApiPort}/slow-rpc", [
                'delay' => 2000
            ]);
        } catch (\Exception $e) {
            // Ignore error for load test
        }

        // 2. Database: insert log
        try {
            DB::table('logs')->insert([
                'message' => 'Laravel Octane request',
                'created_at' => now()
            ]);
        } catch (\Exception $e) {
        }

        // 3. RabbitMQ: send message using fast ext-amqp (same as Symfony)
        try {
            $amqpConn = new \AMQPConnection([
                'host' => config('app.rabbitmq_host'),
                'port' => 5672,
                'login' => config('app.rabbitmq_user'),
                'password' => config('app.rabbitmq_password')
            ]);
            $amqpConn->connect();
            $channel = new \AMQPChannel($amqpConn);
            $exchange = new \AMQPExchange($channel);
            $queue = new \AMQPQueue($channel);
            $queue->setName('test_queue');
            $queue->setFlags(\AMQP_DURABLE);
            $queue->declareQueue();
            
            $exchange->publish('Hello from Laravel', 'test_queue');
            $amqpConn->disconnect();
        } catch (\Exception $e) {
            // Log error if needed: Log::error($e->getMessage());
        }

        // 4. File: write to storage/logs/app.log
        try {
            file_put_contents(storage_path('logs/app.log'), now()->toDateTimeString() . PHP_EOL, FILE_APPEND);
        } catch (\Exception $e) {
        }

        $endTime = microtime(true);
        $endDateTime = \DateTime::createFromFormat('U.u', sprintf('%.6F', $endTime));
        $durationMs = (int)(round(($endTime - $startTime) * 1000));

        return response()->json([
            'status' => 'ok',
            'source' => 'laravel-octane',
            'start_time' => $startDateTime->format('Y-m-d H:i:s.v'),
            'end_time' => $endDateTime->format('Y-m-d H:i:s.v'),
            'duration_ms' => $durationMs
        ]);
    }
}
