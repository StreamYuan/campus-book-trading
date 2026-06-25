export function proxyImageUrl(url) {
  if (!url) return ''
  if (url.includes('doubanio.com') || url.includes('douban.com')) {
    return '/api/image/proxy?url=' + encodeURIComponent(url)
  }
  return url
}

export function getBookCoverUrl(book) {
  if (!book) return ''
  if (book.coverImg) {
    if (book.coverImg.startsWith('/api/file/')) return book.coverImg
    if (book.coverImg.startsWith('http')) return proxyImageUrl(book.coverImg)
    return book.coverImg
  }
  const title = encodeURIComponent(book.bookName || '')
  return `/api/book/cover/${book.id}?title=${title}`
}
