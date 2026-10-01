package com.hyx.quanlydoan.util;

import org.springframework.ui.Model;

import java.util.Collections;
import java.util.List;

public class PaginationUtil {

    /**
     * Cắt danh sách theo trang (in-memory pagination) và gán các thuộc tính phân trang vào Model.
     *
     * @param list danh sách gốc cần phân trang
     * @param page số trang hiện tại (1-indexed)
     * @param pageSize số bản ghi mỗi trang (mặc định 5, riêng Hội đồng là 4)
     * @param model Spring MVC Model
     * @param <T> kiểu phần tử
     * @return danh sách phần tử của trang hiện tại
     */
    public static <T> List<T> paginate(List<T> list, Integer page, int pageSize, Model model) {
        if (pageSize <= 0) {
            pageSize = 5;
        }

        int totalItems = (list != null) ? list.size() : 0;
        int totalPages = (int) Math.ceil((double) totalItems / pageSize);
        if (totalPages <= 0) {
            totalPages = 1;
        }

        int currentPage = (page != null && page > 0) ? page : 1;
        if (currentPage > totalPages) {
            currentPage = totalPages;
        }

        int fromIndex = (currentPage - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, totalItems);

        List<T> pageItems;
        if (list == null || fromIndex >= totalItems) {
            pageItems = Collections.emptyList();
        } else {
            pageItems = list.subList(fromIndex, toIndex);
        }

        model.addAttribute("currentPage", currentPage);
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", totalItems);

        return pageItems;
    }
}
