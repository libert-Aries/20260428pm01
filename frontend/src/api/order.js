import request from '../utils/request'

export function getAllOrders() {
  return request({
    url: '/orders',
    method: 'get'
  })
}

export function getOrdersByStatus(status) {
  return request({
    url: `/orders/status/${status}`,
    method: 'get'
  })
}

export function getOrderById(id) {
  return request({
    url: `/orders/${id}`,
    method: 'get'
  })
}

export function countOrdersByStatus(status) {
  return request({
    url: `/orders/count/${status}`,
    method: 'get'
  })
}

export function createOrder(data) {
  return request({
    url: '/orders',
    method: 'post',
    data
  })
}

export function updateOrder(id, data) {
  return request({
    url: `/orders/${id}`,
    method: 'put',
    data
  })
}

export function deleteOrder(id) {
  return request({
    url: `/orders/${id}`,
    method: 'delete'
  })
}

export function approveOrder(id) {
  return request({
    url: `/orders/${id}/approve`,
    method: 'post'
  })
}

export function receiveOrder(id) {
  return request({
    url: `/orders/${id}/receive`,
    method: 'post'
  })
}

export function cancelOrder(id) {
  return request({
    url: `/orders/${id}/cancel`,
    method: 'post'
  })
}