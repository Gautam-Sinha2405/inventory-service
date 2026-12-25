
package com.training.demo.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.training.demo.dto.ProductRequestDto;
import com.training.demo.dto.ProductResponseDto;
import com.training.demo.entity.Product;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    // Convert request DTO into Product entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "reservedQuantity", ignore = true)
    Product toEntity(ProductRequestDto request);

    // Convert Product entity into response DTO
    ProductResponseDto toResponse(Product product);
}
