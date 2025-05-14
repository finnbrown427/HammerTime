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

    /**
     * This method calculates the pagination for the renovation details page.
     * It takes the model, a list of all tasks, the current page number, and the page size as parameters.
     * It calculates the total number of pages and retrieves the tasks for the current page.
     * The paginated tasks and pagination attributes are added to the model.
     * @param model the model to add attributes to
     * @param allTasks the list of all tasks (ideally belonging to the displayed renovation)
     * @param page the current page number
     * @param pageSize the number of tasks per page
     */
    public void calculateTaskPagination(Model model, List<Task> allTasks, int page, int pageSize, boolean isPublicRecord) {
        if (allTasks.isEmpty()) {
            model.addAttribute("totalTasks", 0);
            model.addAttribute("pagedTasks", 0);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 0);
            model.addAttribute("baseUrl", !isPublicRecord ? "renovationDetails?page=" : "browseRenovationDetails?page=");
            model.addAttribute("pageSize", 0);
            return;
        }
        int totalPages = (int) Math.ceil((double) allTasks.size() / pageSize);

        // Handle incorrect page size and page number
        if (pageSize <= 0) {
            pageSize = defaultPageSize;
        }
        if (page <= 0) {
            page = 1;
        } else if (page > totalPages) {
            page = totalPages;
        }

        int fromIndex = Math.min((page - 1) * pageSize, allTasks.size());
        int toIndex = Math.min(fromIndex + pageSize, allTasks.size());

        List<Task> pagedTasks = allTasks.subList(fromIndex, toIndex);
        // Pagination attributes
        model.addAttribute("totalElements", allTasks.size());
        model.addAttribute("pagedTasks", pagedTasks);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("baseUrl", !isPublicRecord ? "renovationDetails?page=" : "browseRenovationDetails?page=");
        model.addAttribute("pageSize", pageSize);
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
        int totalPages = (int) Math.ceil((double) allRecords.size() / pageSize);
        int fromIndex = Math.min((page - 1) * pageSize, allRecords.size());
        int toIndex = Math.min(fromIndex + pageSize, allRecords.size());

        List<RenovationRecord> pagedRecords = allRecords.subList(fromIndex, toIndex);
        // Pagination attributes
        model.addAttribute("totalElements", allRecords.size());
        model.addAttribute("pagedRecords", pagedRecords);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("baseUrl",  "browseRenovationsPage?page=" );
        model.addAttribute("pageSize", pageSize);
    }
}
