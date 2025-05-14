package nz.ac.canterbury.seng302.homehelper.service;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.util.List;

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
     * @param allTasks the list of all tasks (ideally belonging to the displayed renovation)
     * @param page the current page number
     * @param pageSize the number of tasks per page
     * @param isPublicRecord whether the record is public
     */
    public void calculateTaskPagination(Model model, List<Task> allTasks, int page, int pageSize, boolean isPublicRecord) {
        // Handle incorrect page size and page number
        if (pageSize <= 0) {
            pageSize = 2;
        }
        if (page <= 0) {
            page = 1;
        }

        if (allTasks.isEmpty()) {
            setUpPagination(model, NO_ELEMENTS, NO_ELEMENTS, NO_ELEMENTS, !isPublicRecord ? "renovationDetails?page=" : "browseRenovationDetails?page=", NO_ELEMENTS);
            model.addAttribute("pagedTasks", List.of());
            return;
        }

        int totalPages = (int) Math.ceil((double) allTasks.size() / pageSize);
        if (page > totalPages) {
            page = totalPages;
        }

        int fromIndex = Math.min((page - 1) * pageSize, allTasks.size());
        int toIndex = Math.min(fromIndex + pageSize, allTasks.size());

        List<Task> pagedTasks = allTasks.subList(fromIndex, toIndex);
        // Pagination attributes

        setUpPagination(model, allTasks.size(), page, totalPages, !isPublicRecord ? "renovationDetails?page=" : "browseRenovationDetails?page=", pageSize);
        model.addAttribute("pagedTasks", pagedTasks);
    }

    /**
     * This method calculates the pagination for the renovation details page.
     * It takes the model, a list of all renovation records, the current page number, and the page size as parameters.
     * It calculates the total number of pages and retrieves the renovation records for the current page.
     * The paginated renovation records and pagination attributes are added to the model.
     * @param model the model to add attributes to
     * @param allRecords the list of all renovation records (ideally belonging to the displayed renovation)
     * @param page the current page number
     * @param pageSize the number of renovation records per page
     */
    public void calculateRenovationRecordPagination(Model model, List<RenovationRecord> allRecords, int page, int pageSize) {
        if (pageSize <= 0) {
            pageSize = 2;
        }
        if (page <= 0) {
            page = 1;
        }

        if (allRecords.isEmpty()) {
            setUpPagination(model, NO_ELEMENTS, NO_ELEMENTS, NO_ELEMENTS, "browseRenovationsPage?page=", NO_ELEMENTS);
            model.addAttribute("pagedRecords", List.of());
            return;
        }

        int totalPages = (int) Math.ceil((double) allRecords.size() / pageSize);
        if (page > totalPages) {
            page = totalPages;
        }

        int fromIndex = Math.min((page - 1) * pageSize, allRecords.size());
        int toIndex = Math.min(fromIndex + pageSize, allRecords.size());

        List<RenovationRecord> pagedRecords = allRecords.subList(fromIndex, toIndex);
        // Pagination attributes
        setUpPagination(model, allRecords.size(), page, totalPages, "browseRenovationsPage?page=", pageSize);
        model.addAttribute("pagedRecords", pagedRecords);
    }

    public void calculateRenovationRecordPagination(Model model, List<RenovationRecord> allRecords, int page, int pageSize, String baseUrl) {
        if (pageSize <= 0) {
            pageSize = 2;
        }
        if (page <= 0) {
            page = 1;
        }

        if (allRecords.isEmpty()) {
            setUpPagination(model, NO_ELEMENTS, NO_ELEMENTS, NO_ELEMENTS, baseUrl, NO_ELEMENTS);
            model.addAttribute("pagedRecords", List.of());
            return;
        }

        int totalPages = (int) Math.ceil((double) allRecords.size() / pageSize);
        if (page > totalPages) {
            page = totalPages;
        }

        int fromIndex = Math.min((page - 1) * pageSize, allRecords.size());
        int toIndex = Math.min(fromIndex + pageSize, allRecords.size());

        List<RenovationRecord> pagedRecords = allRecords.subList(fromIndex, toIndex);

        // Pagination attributes
        setUpPagination(model, allRecords.size(), page, totalPages, baseUrl, pageSize);
        model.addAttribute("pagedRecords", pagedRecords);
    }

}
