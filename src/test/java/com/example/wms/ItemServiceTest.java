package com.example.wms;

import com.example.wms.dto.ItemRequest;
import com.example.wms.repo.ItemRepository;
import com.example.wms.service.ConflictException;
import com.example.wms.service.ItemService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {
    @Mock ItemRepository items;
    @InjectMocks ItemService service;

    @Test
    void duplicateSkuIsRejected() {
        when(items.existsBySku("SKU-1")).thenReturn(true);
        assertThatThrownBy(() -> service.create(new ItemRequest("SKU-1", "Box", BigDecimal.TEN)))
            .isInstanceOf(ConflictException.class);
        verify(items, never()).save(any());
    }
}
