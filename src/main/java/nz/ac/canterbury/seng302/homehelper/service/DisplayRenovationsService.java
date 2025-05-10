package nz.ac.canterbury.seng302.homehelper.service;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.util.List;

/**
 * Service to assist display renovations and their details
 */
@Service
public class DisplayRenovationsService {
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
    public void calculatePagination(Model model, List<Task> allTasks, int page, int pageSize, boolean isPublicRecord) {
        int totalPages = (int) Math.ceil((double) allTasks.size() / pageSize);
        int fromIndex = Math.min((page - 1) * pageSize, allTasks.size());
        int toIndex = Math.min(fromIndex + pageSize, allTasks.size());

        List<Task> pagedTasks = allTasks.subList(fromIndex, toIndex);
        // Pagination attributes
        model.addAttribute("totalTasks", allTasks.size());
        model.addAttribute("pagedTasks", pagedTasks);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("baseUrl", !isPublicRecord ? "renovationDetails?page=" : "browseRenovationDetails?page=");
        model.addAttribute("pageSize", pageSize);
    }
}
