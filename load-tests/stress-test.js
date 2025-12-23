import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  scenarios: {
    // low: {
    //   executor: 'constant-vus',
    //   vus: 10,
    //   duration: '10s',
    // },
    // medium: {
    //   executor: 'constant-vus',
    //   vus: 40,
    //   duration: '30s',
    //   startTime: '10s',
    // },
    high: {
      executor: 'constant-vus',
      vus: 2000,
      duration: '30s',
      // startTime: '40s',
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.01'], // Ошибок должно быть меньше 1%
    http_req_duration: ['p(95)<5000'], // 95% запросов должны быть быстрее 5с (учитывая delay=2000мс)
  },
};

export default function () {
  const url = __ENV.TARGET_URL;
  if (!url) {
    // Для отладки, если переменная не задана
    console.error("TARGET_URL environment variable is required");
    return;
  }

  const res = http.get(url);
  
  check(res, {
    'status is 200': (r) => r.status === 200,
    'body contains status ok': (r) => r.body && (r.body.includes('"status":"ok"') || r.body.includes('"status": "ok"')),
  });
  
  // Небольшая задержка, чтобы эмулировать реальное поведение пользователя 
  // и не перегружать сетевой стек k6 при большом количестве VUs
  sleep(0.1);
}
