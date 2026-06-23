export function proxyImageUrl(url) {
  if (!url) return ''
  if (url.startsWith('http')) {
    return '/api/image/proxy?url=' + encodeURIComponent(url)
  }
  return url
}

export function getBookCoverUrl(book) {
  if (book.coverImg && book.coverImg.startsWith('/api/file/')) {
    return book.coverImg
  }
  return '/api/book/cover/' + book.id
}
