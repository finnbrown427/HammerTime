package nz.ac.canterbury.seng302.homehelper.service;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service to assist display renovations and their details
 */
@Service
public class DisplayRenovationsService {
    private final int defaultPageSize = 2;
    private static final int NO_ELEMENTS = 0;



    /**
     * This method sets up the pagination attributes for the model.
     * @param model the model to add attributes to
     * @param totalElements the total number of elements
     * @param currentPage the current page number
     * @param totalPages the total number of pages
     * @param baseUrl the base URL for pagination links
     * @param pageSize the number of elements per page
     */
    private void setUpPagination(Model model, int totalElements, int currentPage, int totalPages, String baseUrl, int pageSize) {
        model.addAttribute("totalElements", totalElements);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("baseUrl", baseUrl);
        model.addAttribute("pageSize", pageSize);
    }


    /**
     * This method calculates the pagination for the renovation details page.
     * It takes the model, a list of all tasks, the current page number, and the page size as parameters.
     * It calculates the total number of pages and retrieves the tasks for the current page.
     * The paginated tasks and pagination attributes are added to the model.
     * @param model the model to add attributes to
     */
    public void calculateTaskPagination(Model model, Page<Task> pagedRecords, boolean isPublicRecord) {
        int totalPages = pagedRecords.getTotalPages();
        int currentPage = pagedRecords.getNumber() + 1; // Page is 0-indexed
        int pageSize = pagedRecords.getSize();
        int totalElements = (int) pagedRecords.getTotalElements();

        if (totalPages == 0) {
            setUpPagination(model, 0, 0, 0, !isPublicRecord ? "renovationDetails?page=" : "browseRenovationDetails?page=", pageSize);
            model.addAttribute("pagedRecords", List.of());
            return;
        }

        setUpPagination(model, totalElements, currentPage, totalPages, !isPublicRecord ? "renovationDetails?page=" : "browseRenovationDetails?page=", pageSize);
        model.addAttribute("pagedTasks", pagedRecords.getContent());
    }

    /**
     * This method calculates the pagination for the renovation details page.
     * It uses the import spring data pagination module/object to get the total number of pages and the current page number.
     * @param model the model to add attributes to
     * @param pagedRecords the paginated renovation records
     * @param baseUrl the base URL for pagination links
     */
    public void calculateRenovationRecordPagination(Model model, Page<RenovationRecord> pagedRecords, String baseUrl) {
        int totalPages = pagedRecords.getTotalPages();
        int currentPage = pagedRecords.getNumber() + 1; // Page is 0-indexed
        int pageSize = pagedRecords.getSize();
        int totalElements = (int) pagedRecords.getTotalElements();

        if (totalPages == 0) {
            setUpPagination(model, 0, 0, 0, baseUrl, pageSize);
            model.addAttribute("pagedRecords", List.of());
            return;
        }

        setUpPagination(model, totalElements, currentPage, totalPages, baseUrl, pageSize);
        model.addAttribute("pagedRecords", pagedRecords.getContent());
    }



}
