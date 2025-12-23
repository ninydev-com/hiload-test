<?php

namespace App\Controller;

use Symfony\Bundle\FrameworkBundle\Controller\AbstractController;
use Symfony\Component\HttpFoundation\JsonResponse;
use Symfony\Component\Routing\Attribute\Route;
use Symfony\Contracts\HttpClient\HttpClientInterface;
use Doctrine\DBAL\Connection;
use OpenApi\Attributes as OA;

class ExecuteController extends AbstractController
{
    #[Route('/execute', name: 'app_execute', methods: ['GET'])]
    #[OA\Get(
        path: '/execute',
        summary: 'Execute load test scenario',
        responses: [
            new OA\Response(
                response: 200,
                description: 'Returns ok status',
                content: new OA\JsonContent(
                    properties: [
                        new OA\Property(property: 'status', type: 'string', example: 'ok'),
                        new OA\Property(property: 'source', type: 'string', example: 'symfony'),
                        new OA\Property(property: 'start_time', type: 'string', example: '2025-12-22 12:00:00.123'),
                        new OA\Property(property: 'end_time', type: 'string', example: '2025-12-22 12:00:02.123'),
                        new OA\Property(property: 'duration_ms', type: 'integer', example: 2005)
                    ]
                )
            )
        ]
    )]
    public function execute(
        HttpClientInterface $httpClient,
        Connection $connection,
        string $mockApiPort
    ): JsonResponse {
        $startTime = microtime(true);
        $startDateTime = \DateTime::createFromFormat('U.u', sprintf('%.6F', $startTime));
        
        // 1. HTTP Request to Mock API
        try {
            $httpClient->request('GET', "http://mock-api:{$mockApiPort}/slow-rpc?delay=2000")->getContent();
        } catch (\Exception $e) {
            // Log error or ignore for load test
        }

        // 2. Database: insert log
        try {
            $connection->executeStatement(
                "INSERT INTO logs (message, created_at) VALUES (?, ?)",
                ['Symfony request', (new \DateTime())->format('Y-m-d H:i:s')]
            );
        } catch (\Exception $e) {
        }

        // 3. RabbitMQ: send message using amqp extension
        try {
            $amqpConn = new \AMQPConnection([
                'host' => $_ENV['RABBITMQ_HOST'] ?? 'rabbitmq',
                'port' => 5672,
                'login' => $_ENV['RABBITMQ_USER'] ?? 'user',
                'password' => $_ENV['RABBITMQ_PASSWORD'] ?? 'password'
            ]);
            $amqpConn->connect();
            $channel = new \AMQPChannel($amqpConn);
            $exchange = new \AMQPExchange($channel);
            $queue = new \AMQPQueue($channel);
            $queue->setName('test_queue');
            $queue->setFlags(AMQP_DURABLE);
            $queue->declareQueue();
            
            $exchange->publish('Hello from Symfony', 'test_queue');
            $amqpConn->disconnect();
        } catch (\Exception $e) {
        }

        // 4. File: write to storage/logs/app.log
        $logDir = $this->getParameter('kernel.project_dir') . '/var/log';
        if (!is_dir($logDir)) {
            mkdir($logDir, 0777, true);
        }
        file_put_contents($logDir . '/app.log', date('Y-m-d H:i:s') . PHP_EOL, FILE_APPEND);

        $endTime = microtime(true);
        $endDateTime = \DateTime::createFromFormat('U.u', sprintf('%.6F', $endTime));
        $durationMs = (int)(round(($endTime - $startTime) * 1000));

        return new JsonResponse([
            'status' => 'ok',
            'source' => 'symfony',
            'start_time' => $startDateTime->format('Y-m-d H:i:s.v'),
            'end_time' => $endDateTime->format('Y-m-d H:i:s.v'),
            'duration_ms' => $durationMs
        ]);
    }
}
