package com.example.app.map;

import com.example.app.map.objects.Park;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MapControllerTest {

    @Mock
    private MapObjectService service;

    @InjectMocks
    private MapController mapController;

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Test
    void getFilteredMapObjectsReturnsOk() {
        Park park = new Park();
        park.setName("Stadtpark");
        when((List) service.getFilteredMapObjects(null, null, null, null, "Bearer token"))
                .thenReturn(List.of(park));

        var response = mapController.getFilteredMapObjects("Bearer token", null, null, null, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(1);
    }

    @Test
    void getFilterOptionsReturnsOk() {
        FilterOptionsDTO dto = new FilterOptionsDTO();
        dto.categories = List.of("PARK", "RESTAURANT");
        dto.maxRating = 5.0;
        when(service.getFilterOptions()).thenReturn(dto);

        var response = mapController.getFilterOptions();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().categories).containsExactly("PARK", "RESTAURANT");
    }
}
