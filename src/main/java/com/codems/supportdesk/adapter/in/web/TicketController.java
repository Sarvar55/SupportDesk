package com.codems.supportdesk.adapter.in.web;

import com.codems.supportdesk.application.port.in.TicketUseCase;
import com.codems.supportdesk.common.constants.ApplicationConstants;
import com.codems.supportdesk.domain.model.Comment;
import com.codems.supportdesk.domain.model.Priority;
import com.codems.supportdesk.domain.model.Ticket;
import com.codems.supportdesk.domain.model.TicketStatus;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = ApplicationConstants.API_PREFIX + "/tickets", version = ApplicationConstants.DEFAULT_API_VERSION)
public class TicketController {

    private final TicketUseCase tickets;

    public TicketController(TicketUseCase tickets) {
        this.tickets = tickets;
    }

    @PostMapping
    @Operation(summary = "Create a ticket")
    public ResponseEntity<BaseResponse<TicketResponse>> create(@Valid @RequestBody CreateTicketRequest request) {
        Ticket ticket = tickets.create(new TicketUseCase.CreateTicketCommand(
                request.title(), request.description(), request.priority()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(TicketResponse.from(ticket), HttpStatus.CREATED.value()));
    }

    @GetMapping
    @Operation(summary = "List tickets visible to the current role")
    public ResponseEntity<BaseResponse<List<TicketResponse>>> list() {
        List<TicketResponse> response = tickets.listVisibleTickets().stream()
                .map(TicketResponse::from)
                .toList();
        return ResponseEntity.ok(BaseResponse.success(response, HttpStatus.OK.value()));
    }

    @GetMapping("/{ticketId}")
    @Operation(summary = "Get an accessible ticket")
    public ResponseEntity<BaseResponse<TicketResponse>> get(@PathVariable long ticketId) {
        TicketResponse response = TicketResponse.from(tickets.get(ticketId));
        return ResponseEntity.ok(BaseResponse.success(response, HttpStatus.OK.value()));
    }

    @PatchMapping("/{ticketId}/assignment")
    @Operation(summary = "Assign a ticket to an enabled agent")
    public ResponseEntity<BaseResponse<TicketResponse>> assign(
            @PathVariable long ticketId, @Valid @RequestBody AssignTicketRequest request) {
        TicketResponse response = TicketResponse.from(tickets.assign(
                new TicketUseCase.AssignTicketCommand(ticketId, request.agentId())));
        return ResponseEntity.ok(BaseResponse.success(response, HttpStatus.OK.value()));
    }

    @PatchMapping("/{ticketId}/assignment/automatic")
    @Operation(summary = "Assign using the configured strategy (least-loaded by default)")
    public ResponseEntity<BaseResponse<TicketResponse>> assignAutomatically(@PathVariable long ticketId) {
        TicketResponse response = TicketResponse.from(tickets.assignAutomatically(ticketId));
        return ResponseEntity.ok(BaseResponse.success(response, HttpStatus.OK.value()));
    }

    @PatchMapping("/{ticketId}/status")
    @Operation(summary = "Perform a safe ticket status transition")
    public ResponseEntity<BaseResponse<TicketResponse>> changeStatus(
            @PathVariable long ticketId, @Valid @RequestBody ChangeStatusRequest request) {
        TicketResponse response = TicketResponse.from(tickets.changeStatus(
                new TicketUseCase.ChangeStatusCommand(ticketId, request.status())));
        return ResponseEntity.ok(BaseResponse.success(response, HttpStatus.OK.value()));
    }

    @PostMapping("/{ticketId}/comments")
    @Operation(summary = "Add a comment to an accessible, non-closed ticket")
    public ResponseEntity<BaseResponse<CommentResponse>> addComment(
            @PathVariable long ticketId, @Valid @RequestBody AddCommentRequest request) {
        Comment comment = tickets.addComment(new TicketUseCase.AddCommentCommand(ticketId, request.content()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success(CommentResponse.from(comment), HttpStatus.CREATED.value()));
    }

    @GetMapping("/{ticketId}/comments")
    @Operation(summary = "List comments of an accessible ticket")
    public ResponseEntity<BaseResponse<List<CommentResponse>>> comments(@PathVariable long ticketId) {
        List<CommentResponse> response = tickets.listComments(ticketId).stream()
                .map(CommentResponse::from)
                .toList();
        return ResponseEntity.ok(BaseResponse.success(response, HttpStatus.OK.value()));
    }

    public record CreateTicketRequest(
            @NotBlank @Size(max = 160) String title,
            @NotBlank @Size(max = 10_000) String description,
            @NotNull Priority priority
    ) {}

    public record AssignTicketRequest(@NotNull Long agentId) {}
    public record ChangeStatusRequest(@NotNull TicketStatus status) {}
    public record AddCommentRequest(@NotBlank @Size(max = 4000) String content) {}

    public record TicketResponse(Long id, String title, String description, Priority priority,
                                 TicketStatus status, Long requesterId, Long assigneeId,
                                 Instant slaDueAt, boolean escalated, Instant createdAt, Instant updatedAt) {
        static TicketResponse from(Ticket ticket) {
            return new TicketResponse(ticket.id(), ticket.title(), ticket.description(), ticket.priority(),
                    ticket.status(), ticket.requesterId(), ticket.assigneeId(), ticket.slaDueAt(),
                    ticket.escalated(), ticket.createdAt(), ticket.updatedAt());
        }
    }

    public record CommentResponse(Long id, Long ticketId, Long authorId, String content, Instant createdAt) {
        static CommentResponse from(Comment comment) {
            return new CommentResponse(comment.id(), comment.ticketId(), comment.authorId(),
                    comment.content(), comment.createdAt());
        }
    }
}
