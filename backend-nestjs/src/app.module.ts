import { Module } from '@nestjs/common';
import { TypeOrmModule } from '@nestjs/typeorm';
import { HttpModule } from '@nestjs/axios';
import { ClientsModule, Transport } from '@nestjs/microservices';
import { ExecuteController } from './execute.controller';
import { Log } from './log.entity';

@Module({
  imports: [
    TypeOrmModule.forRoot({
      type: 'postgres',
      host: process.env.DB_HOST || 'postgres',
      port: parseInt(process.env.DB_PORT, 10) || 5432,
      username: process.env.DB_USERNAME || 'user',
      password: process.env.DB_PASSWORD || 'password',
      database: process.env.DB_DATABASE || 'hiload_db',
      entities: [Log],
      synchronize: false, // Table already exists from init.sql
    }),
    TypeOrmModule.forFeature([Log]),
    HttpModule,
    ClientsModule.register([
      {
        name: 'RABBITMQ_SERVICE',
        transport: Transport.RMQ,
        options: {
          urls: [
            `amqp://${process.env.RABBITMQ_USER || 'user'}:${
              process.env.RABBITMQ_PASSWORD || 'password'
            }@${process.env.RABBITMQ_HOST || 'rabbitmq'}:5672`,
          ],
          queue: 'test_queue',
          queueOptions: {
            durable: true,
          },
        },
      },
    ]),
  ],
  controllers: [ExecuteController],
})
export class AppModule {}
