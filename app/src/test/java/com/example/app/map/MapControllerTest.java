package com.example.app.map;

import com.example.app.map.objects.Park;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MapControllerTest {

    @Mock
    private MapObjectService service;

    @InjectMocks
    private MapController mapController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(mapController).build();
    }

    @Test
    void getFilteredMapObjectsForwardsQueryParamsAndReturnsJsonBody() throws Exception {
        Park park = new Park();
        park.setName("Stadtpark");
        park.setRating(4.2);
        doReturn(List.of(park)).when(service)
                .getFilteredMapObjects("PARK", true, false, 3.0, "Bearer token");

        mockMvc.perform(get("/map")
                        .header("Authorization", "Bearer token")
                        .param("category", "PARK")
                        .param("isOpen", "true")
                        .param("visited", "false")
                        .param("rating", "3.0"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Stadtpark"))
                .andExpect(jsonPath("$[0].rating").value(4.2))
                .andExpect(jsonPath("$[0].category").value("PARK"));

        verify(service).getFilteredMapObjects("PARK", true, false, 3.0, "Bearer token");
    }

    @Test
    void getFilteredMapObjectsRequiresAuthorizationHeader() throws Exception {
        mockMvc.perform(get("/map"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void getFilterOptionsReturnsCategoriesAndMaxRating() throws Exception {
        FilterOptionsDTO dto = new FilterOptionsDTO();
        dto.categories = List.of(MapObjectType.PARK, MapObjectType.RESTAURANT);
        dto.maxRating = 5.0;
        when(service.getFilterOptions()).thenReturn(dto);

        mockMvc.perform(get("/map/filter-options"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.categories", hasSize(2)))
                .andExpect(jsonPath("$.categories", containsInAnyOrder("PARK", "RESTAURANT")))
                .andExpect(jsonPath("$.maxRating").value(5.0));

        verify(service).getFilterOptions();
    }
}
