package com.cyberalcon.client_management.service.impl;

import com.cyberalcon.client_management.dto.ClientResponse;
import com.cyberalcon.client_management.repository.ClientRepository;
import com.cyberalcon.client_management.service.ClientService;
import com.cyberalcon.user_management.dto.PagedResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;

    @Override
    public PagedResponse<ClientResponse> getAllClients(
            String name,
            String type,
            int page,
            int size
    ) {
        log.info("Searching clients | name={}, type={}, page={}, size={}",
                name, type, page, size);

        PageRequest pageable = PageRequest.of(page, size);
        Page<ClientResponse> result =
                clientRepository.searchClients(name, type, pageable);

        if (page >= result.getTotalPages() && result.getTotalPages() > 0) {
            throw new IllegalArgumentException("Invalid page number");
        }

        return new PagedResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );
    }

    @Override
    public List<ClientResponse> getAllClients() {

        log.info("Fetching all active clients (dropdown)");

        return clientRepository.findAllActiveClients();
    }


}
