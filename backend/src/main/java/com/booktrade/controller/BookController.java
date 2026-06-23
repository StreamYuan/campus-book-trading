package com.booktrade.controller;

import com.booktrade.dto.BookPublishDTO;
import com.booktrade.dto.BookSearchDTO;
import com.booktrade.service.BookService;
import com.booktrade.util.JwtUtil;
import com.booktrade.vo.BookVO;
import com.booktrade.vo.PageVO;
import com.booktrade.vo.ResultVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 图书控制器
 */
@RestController
@RequestMapping("/api/book")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;
    private final JwtUtil jwtUtil;

    /**
     * 发布图书
     */
    @PostMapping("/publish")
    public ResultVO<Void> publish(@RequestHeader("Authorization") String authHeader,
                                  @Valid @RequestBody BookPublishDTO dto) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        bookService.publish(userId, dto);
        return ResultVO.success("发布成功", null);
    }

    /**
     * 获取图书列表（分页+搜索）
     */
    @GetMapping("/list")
    public ResultVO<PageVO<BookVO>> getBookList(@Valid BookSearchDTO dto) {
        var page = bookService.getBookList(dto);
        var pageVO = new PageVO<>(page.getTotal(), page.getPages(), page.getCurrent(), page.getSize(), page.getRecords());
        return ResultVO.success(pageVO);
    }

    /**
     * 获取图书详情
     */
    @GetMapping("/detail/{id}")
    public ResultVO<BookVO> getBookById(@PathVariable Long id) {
        var bookVO = bookService.getBookById(id);
        return ResultVO.success(bookVO);
    }

    /**
     * 修改图书
     */
    @PutMapping("/update/{id}")
    public ResultVO<Void> updateBook(@RequestHeader("Authorization") String authHeader,
                                     @PathVariable Long id,
                                     @Valid @RequestBody BookPublishDTO dto) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        bookService.updateBook(userId, id, dto);
        return ResultVO.success("修改成功", null);
    }

    /**
     * 修改图书状态（上架/下架）
     */
    @PutMapping("/status/{id}")
    public ResultVO<Void> updateBookStatus(@RequestHeader("Authorization") String authHeader,
                                           @PathVariable Long id,
                                           @RequestParam Integer status) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        bookService.updateBookStatus(userId, id, status);
        return ResultVO.success("操作成功", null);
    }

    /**
     * 获取热门图书
     */
    @GetMapping("/hot")
    public ResultVO<List<BookVO>> getHotBooks() {
        var list = bookService.getHotBooks();
        return ResultVO.success(list);
    }

    /**
     * 获取我的图书
     */
    @GetMapping("/my")
    public ResultVO<PageVO<BookVO>> getMyBooks(@RequestHeader("Authorization") String authHeader,
                                               @RequestParam(defaultValue = "1") Integer page,
                                               @RequestParam(defaultValue = "12") Integer size) {
        var token = authHeader.replace("Bearer ", "");
        var userId = jwtUtil.getUserIdFromToken(token);
        var bookPage = bookService.getMyBooks(userId, page, size);
        var pageVO = new PageVO<>(bookPage.getTotal(), bookPage.getPages(), bookPage.getCurrent(), bookPage.getSize(), bookPage.getRecords());
        return ResultVO.success(pageVO);
    }
}