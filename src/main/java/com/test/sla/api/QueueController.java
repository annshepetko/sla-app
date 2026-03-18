package com.test.sla.api;

import com.test.sla.application.QueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class QueueController {

    private final QueueService queueService;
    private final TicketMapper ticketMapper;

    @GetMapping("/queue")
    public ResponseEntity<List<TicketResponse>> getQueue(
            @PageableDefault(size = 50) 
            @SortDefault.SortDefaults({
                @SortDefault(sort = "dueAt", direction = Sort.Direction.ASC),
                @SortDefault(sort = "severity", direction = Sort.Direction.ASC),
                @SortDefault(sort = "customerTier", direction = Sort.Direction.ASC),
                @SortDefault(sort = "createdAt", direction = Sort.Direction.ASC)
            })
            Pageable pageable) {
        
        List<TicketResponse> response = queueService.getSortedQueue(pageable).stream()
                .map(ticketMapper::toResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(response);
    }
}
