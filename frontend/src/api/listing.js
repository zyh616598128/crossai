import request from './request'

export function generateListing(data) {
  return request({
    url: '/listing/generate',
    method: 'post',
    data
  })
}

export function optimizeListing(data) {
  return request({
    url: '/listing/optimize',
    method: 'post',
    data
  })
}

export function translate(data) {
  return request({
    url: '/listing/translate',
    method: 'post',
    data
  })
}

export function getHistory(params) {
  return request({
    url: '/listing/history',
    method: 'get',
    params
  })
}

export function getQuota() {
  return request({
    url: '/user/quota',
    method: 'get'
  })
}
