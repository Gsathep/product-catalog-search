package com.productcatalog.unit;

import com.productcatalog.application.usecase.SearchProductsUseCase;
import com.productcatalog.domain.model.Category;
import com.productcatalog.domain.model.ProductSearchItem;
import com.productcatalog.domain.port.ProductSearchPort;
import com.productcatalog.domain.port.ProductSearchPort.SearchResultSlice;
import com.productcatalog.presentation.controller.ProductController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ProductController.class)
@Import(SearchProductsUseCase.class)
class ProductControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductSearchPort productSearchPort;

    @Test
    void returnsOnlyPublicDtoFieldsOnSuccess() throws Exception {
        when(productSearchPort.searchActiveProducts(any()))
                .thenReturn(new SearchResultSlice(
                        List.of(new ProductSearchItem("FIX-001", "Alpha Drill", Category.TOOLS, 10000L)),
                        1
                ));

        mockMvc.perform(get("/api/products/search")
                        .param("q", "alpha")
                        .param("category", "TOOLS")
                        .param("page", "0")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value("FIX-001"))
                .andExpect(jsonPath("$.items[0].name").value("Alpha Drill"))
                .andExpect(jsonPath("$.items[0].category").value("TOOLS"))
                .andExpect(jsonPath("$.items[0].priceCents").value(10000))
                .andExpect(jsonPath("$.items[0].active").doesNotExist())
                .andExpect(jsonPath("$.items[0].nameKey").doesNotExist())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void returns400JsonForInvalidParametersInsteadOf500() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("category", "TO")
                        .param("page", "-1")
                        .param("size", "abc")
                        .param("q", "x".repeat(81)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.fieldErrors.length()").value(4));

        verifyNoInteractions(productSearchPort);
    }
}
