package ar.edu.unsam.ddso.tp.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ar.edu.unsam.ddso.tp.dto.PageResponseDTO;
import ar.edu.unsam.ddso.tp.dto.PieceResponseDTO;
import ar.edu.unsam.ddso.tp.dto.PieceSearchRequestDTO;
import ar.edu.unsam.ddso.tp.model.Piece;
import ar.edu.unsam.ddso.tp.repository.PieceRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock private PieceRepository pieceRepository;

    private SearchService service;

    @BeforeEach
    void setUp() {
        service = new SearchService(pieceRepository);
    }

    @Test
    void searchReturnsAPageOfPieces() {
        // Given
        Piece piece = new Piece("Diario Clarin", "Edicion 1950");
        piece.setId(1L);
        when(pieceRepository.findAll(ArgumentMatchers.<Specification<Piece>>any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(piece), PageRequest.of(0, 10), 21));

        // When
        PageResponseDTO<PieceResponseDTO> result =
                service.searchPieces(new PieceSearchRequestDTO("diario", null, null, null, null, 0, 10));

        // Then
        assertEquals("Diario Clarin", result.content().get(0).name());
        assertEquals(21, result.totalElements());
        assertEquals(3, result.totalPages());
    }

    @Test
    void searchLimitsThePageSize() {
        // Given
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        when(pieceRepository.findAll(ArgumentMatchers.<Specification<Piece>>any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        // When
        service.searchPieces(new PieceSearchRequestDTO(null, null, null, null, "Prensa", -1, 1000));

        // Then
        verify(pieceRepository).findAll(ArgumentMatchers.<Specification<Piece>>any(), pageable.capture());
        assertEquals(0, pageable.getValue().getPageNumber());
        assertEquals(SearchService.MAX_PAGE_SIZE, pageable.getValue().getPageSize());
    }

    @Test
    void searchUsesTheDefaultPageSizeWhenNoneIsGiven() {
        // Given
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        when(pieceRepository.findAll(ArgumentMatchers.<Specification<Piece>>any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        // When
        service.searchPieces(new PieceSearchRequestDTO(null, null, null, null, null, 0, 0));

        // Then
        verify(pieceRepository).findAll(ArgumentMatchers.<Specification<Piece>>any(), pageable.capture());
        assertEquals(SearchService.DEFAULT_PAGE_SIZE, pageable.getValue().getPageSize());
    }
}
