package nz.ac.canterbury.seng302.homehelper.service;


import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

@Service
public class PaginationService {

    public Pageable getPageable(int page, int pageSize) {
        if (page <= 0) page = 1;
        if (pageSize <= 0) pageSize = 10;

        return PageRequest.of(page - 1, pageSize);
    }

    public <T> Page<T> getPagedList(List<T> fullList, int page, int pageSize, Pageable pageable) {
        int start = Math.min((page - 1) * pageSize, Math.max(0, fullList.size()));
        int end   = Math.min(start + pageSize, fullList.size());
        List<T> slice = start < end ? fullList.subList(start, end) : Collections.emptyList();
        return new PageImpl<>(slice, pageable, fullList.size());
    }

    public int restrictPages(int page, int listLength) {
        if (page >listLength && listLength != 0) {
            return listLength;
        }
        return page;
    }

    public <T> void calculatePagination(Model model, Page<T> pagedItems, String baseUrl) {
        int totalPages = pagedItems.getTotalPages();
        int currentPage = pagedItems.getNumber() + 1; // Page is 0-indexed
        int pageSize = pagedItems.getSize();
        int totalElements = (int) pagedItems.getTotalElements();

        if (totalPages == 0) {
            setUpPagination(model, 0, 0, 0, baseUrl, pageSize);
            return;
        }
        setUpPagination(model, totalElements, currentPage, totalPages, baseUrl, pageSize);
    }

    public static void setUpPagination(Model model, int totalElements, int currentPage, int totalPages, String baseUrl, int pageSize) {
        model.addAttribute("totalElements", totalElements);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("baseUrl", baseUrl);
        model.addAttribute("pageTitleUrl", baseUrl);
        model.addAttribute("pageSize", pageSize);
    }
}
