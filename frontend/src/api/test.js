import request from '../utils/request'

export function testHello() {
  return request({
    url: '/test/hello',
    method: 'get'
  })
}

export function testConnection() {
  return request({
    url: '/test/connection',
    method: 'get'
  })
}