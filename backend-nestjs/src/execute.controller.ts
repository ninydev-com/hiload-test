import { Controller, Get, Inject } from '@nestjs/common';
import { HttpService } from '@nestjs/axios';
import { ClientProxy } from '@nestjs/microservices';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { firstValueFrom } from 'rxjs';
import { Log } from './log.entity';
import * as fs from 'fs/promises';
import * as path from 'path';
import { ApiOperation, ApiResponse, ApiTags } from '@nestjs/swagger';

@ApiTags('execute')
@Controller('execute')
export class ExecuteController {
  constructor(
    private readonly httpService: HttpService,
    @InjectRepository(Log)
    private readonly logRepository: Repository<Log>,
    @Inject('RABBITMQ_SERVICE')
    private readonly client: ClientProxy,
  ) {}

  @Get()
  @ApiOperation({ summary: 'Execute load test scenario' })
  @ApiResponse({ status: 200, description: 'Returns ok status' })
  async execute() {
    const startTime = Date.now();
    const mockApiPort = process.env.MOCK_API_PORT || '8080';
    
    // 1. HTTP Request: GET to mock-api
    try {
      await firstValueFrom(
        this.httpService.get(`http://mock-api:${mockApiPort}/slow-rpc?delay=2000`)
      );
    } catch (error) {
      // Ignore errors for load test
    }

    // 2. Database: TypeORM insert
    try {
      const log = new Log();
      log.message = 'NestJS request';
      await this.logRepository.save(log);
    } catch (error) {
    }

    // 3. RabbitMQ: send message
    try {
      this.client.emit('test_queue', 'Hello from NestJS');
    } catch (error) {
    }

    // 4. File: fs/promises append
    try {
      const logDir = path.join(process.cwd(), 'logs');
      await fs.mkdir(logDir, { recursive: true });
      await fs.appendFile(
        path.join(logDir, 'app.log'),
        `${new Date().toISOString()}\n`
      );
    } catch (error) {
    }

    const endTime = Date.now();
    const durationMs = endTime - startTime;

    return {
      status: 'ok',
      source: 'nestjs',
      start_time: new Date(startTime).toISOString(),
      end_time: new Date(endTime).toISOString(),
      duration_ms: durationMs,
    };
  }
}
