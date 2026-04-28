import request from '../utils/request'

export function getBooks() {
  return request({
    url: '/books',
    method: 'get'
  })
}

export function getBooksByCategoryId(categoryId) {
  return request({
    url: `/books/category/${categoryId}`,
    method: 'get'
  })
}

export function getBookById(id) {
  return request({
    url: `/books/${id}`,
    method: 'get'
  })
}

export function createBook(data) {
  return request({
    url: '/books',
    method: 'post',
    data
  })
}

export function updateBook(id, data) {
  return request({
    url: `/books/${id}`,
    method: 'put',
    data
  })
}

export function deleteBook(id) {
  return request({
    url: `/books/${id}`,
    method: 'delete'
  })
}