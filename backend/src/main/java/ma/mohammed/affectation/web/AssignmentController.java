package ma.mohammed.affectation.web;

import ma.mohammed.affectation.domain.AssignmentStatus;
import ma.mohammed.affectation.service.AssignmentService;
import ma.mohammed.affectation.web.dto.AssignmentRequest;
import ma.mohammed.affectation.web.dto.AssignmentView;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {
    private final AssignmentService service;

    public AssignmentController(AssignmentService service) { this.service = service; }

    @GetMapping
    public List<AssignmentView> list(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.list(from, to);
    }

    @GetMapping("/{id}") public AssignmentView get(@PathVariable Long id) { return service.get(id); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public AssignmentView create(@Valid @RequestBody AssignmentRequest r) { return service.create(r); }

    @PutMapping("/{id}")
    public AssignmentView update(@PathVariable Long id, @Valid @RequestBody AssignmentRequest r) { return service.update(id, r); }

    @PatchMapping("/{id}/status")
    public AssignmentView status(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return service.setStatus(id, AssignmentStatus.valueOf(body.get("status")));
    }

    @PostMapping("/{id}/notify-driver")
    public AssignmentView notifyDriver(@PathVariable Long id) { return service.renotify(id); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
