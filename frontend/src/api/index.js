import { get, post, put, del } from './request'
import request from './request'

export function login(data) {
  return post('/user/login', data)
}

export function register(data) {
  return post('/user/register', data)
}

export function getUserInfo() {
  return get('/user/info')
}

export function updateUserInfo(data) {
  return put('/user/info', data)
}

export function updatePassword(data) {
  return put('/user/password', data)
}

export function uploadAvatar(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/user/avatar', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function uploadBookCover(file) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('folder', 'book')
  return request.post('/file/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function getBookList(params) {
  return get('/book/list', params)
}

export function getBookDetail(id) {
  return get(`/book/detail/${id}`)
}

export function publishBook(data) {
  return post('/book/publish', data)
}

export function updateBook(id, data) {
  return put(`/book/update/${id}`, data)
}

export function updateBookStatus(id, status) {
  return put(`/book/status/${id}`, { status })
}

export function getHotBooks() {
  return get('/book/hot')
}

export function getMyBooks(params) {
  return get('/book/my', params)
}

export function getCategoryList() {
  return get('/category/list')
}

export function createOrder(data) {
  return post('/order/create', data)
}

export function getMyOrders(params) {
  return get('/order/my', params)
}

export function payOrder(id) {
  return put(`/order/${id}/pay`)
}

export function shipOrder(id) {
  return put(`/order/${id}/ship`)
}

export function confirmOrder(id) {
  return put(`/order/${id}/confirm`)
}

export function cancelOrder(id)     { return put(`/order/${id}/cancel`) }
export function completeOrder(id)  { return put(`/order/${id}/complete`) }
export function refundOrder(id)    { return put(`/order/${id}/refund`) }

export function addCollect(bookId) {
  return post(`/collect/add/${bookId}`)
}

export function removeCollect(bookId) {
  return del(`/collect/remove/${bookId}`)
}

export function getMyCollects(params) {
  return get('/collect/my', params)
}

export function checkCollect(bookId) {
  return get(`/collect/check/${bookId}`)
}

export function addComment(data) {
  return post('/comment/add', data)
}

export function getBookComments(bookId, params) {
  return get(`/comment/book/${bookId}`, params)
}

export function sendMessage(data) {
  return post('/message/send', data)
}

export function getConversations() {
  return get('/message/conversations')
}

export function getChatMessages(partnerId) {
  return get(`/message/chat/${partnerId}`)
}

export function getNotifications() {
  return get('/message/notifications')
}

export function getUnreadCount() {
  return get('/message/unread-count')
}

export function readMessage(id) {
  return put(`/message/read/${id}`)
}

export function getAddressList() {
  return get('/address/list')
}

export function addAddress(data) {
  return post('/address/add', data)
}

export function updateAddress(id, data) {
  return put(`/address/${id}`, data)
}

export function deleteAddress(id) {
  return del(`/address/${id}`)
}

export function setDefaultAddress(id) {
  return put(`/address/${id}/default`)
}

export function adminGetUserList(params) {
  return get('/admin/user/list', params)
}

export function adminUpdateUserStatus(id, data) {
  return put(`/admin/user/${id}/status`, data)
}

export function adminGetBookList(params) {
  return get('/admin/book/list', params)
}

export function adminAuditBook(id, data) {
  return put(`/admin/book/${id}/audit`, data)
}

export function adminGetOrderList(params) {
  return get('/admin/order/list', params)
}

export function adminGetStatistics() {
  return get('/admin/statistics')
}

export function adminAddCategory(data) {
  return post('/admin/category', data)
}

export function adminUpdateCategory(id, data) {
  return put(`/admin/category/${id}`, data)
}

export function adminDeleteCategory(id) {
  return del(`/admin/category/${id}`)
}

export function createWanted(data) { return post('/social/wanted', data) }
export function getWantedList(params) { return get('/social/wanted/list', params) }
export function setPriceAlert(data) { return post('/social/alert', data) }
export function checkPriceAlert(bookId) { return get('/social/alert/check', { bookId }) }
export function recordBrowse(data) { return post('/social/browse', data) }
export function getBrowseHistory() { return get('/social/browse/list') }
export function addRating(data) { return post('/social/rating', data) }
export function getUserRatings(userId) { return get(`/social/rating/user/${userId}`) }

export function proxyImage(url) {
  if (!url) return ''
  if (url.includes('doubanio.com') || url.includes('douban.com')) {
    return `/api/image/proxy?url=${encodeURIComponent(url)}`
  }
  return url
}
