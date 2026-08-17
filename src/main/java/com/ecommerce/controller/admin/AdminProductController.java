package com.ecommerce.controller.admin;

import com.ecommerce.common.PageResult;
import com.ecommerce.common.Result;
import com.ecommerce.dto.SkuStockDTO;
import com.ecommerce.dto.SpuAddDTO;
import com.ecommerce.dto.SpuQueryDTO;
import com.ecommerce.dto.SpuUpdateDTO;
import com.ecommerce.service.PmsProductService;
import com.ecommerce.vo.SpuDetailVO;
import com.ecommerce.vo.SpuListVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Api(tags = "管理端-商品管理")
@RestController
@RequestMapping("/admin/product")
public class AdminProductController {

    @Autowired
    private PmsProductService productService;

    @ApiOperation("分页查询SPU列表")
    @GetMapping("/page")
    public Result<PageResult<SpuListVO>> page(SpuQueryDTO dto,
                                              @RequestParam(defaultValue = "1") Integer pageNum,
                                              @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.ok(productService.listPage(dto, pageNum, pageSize));
    }

    @ApiOperation("获取SPU详情")
    @GetMapping("/{id}")
    public Result<SpuDetailVO> getDetail(@PathVariable Long id) {
        return Result.ok(productService.getDetail(id));
    }

    @ApiOperation("新增SPU")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody SpuAddDTO dto) {
        productService.addSpu(dto);
        return Result.ok();
    }

    @ApiOperation("更新SPU")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody SpuUpdateDTO dto) {
        productService.updateSpu(dto);
        return Result.ok();
    }

    @ApiOperation("删除SPU")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        productService.deleteSpu(id);
        return Result.ok();
    }

    @ApiOperation("上架")
    @PutMapping("/onSale/{id}")
    public Result<Void> onSale(@PathVariable Long id) {
        productService.onSale(id);
        return Result.ok();
    }

    @ApiOperation("下架")
    @PutMapping("/offSale/{id}")
    public Result<Void> offSale(@PathVariable Long id) {
        productService.offSale(id);
        return Result.ok();
    }

    @ApiOperation("调整库存")
    @PutMapping("/stock/adjust")
    public Result<Void> adjustStock(@Valid @RequestBody SkuStockDTO dto) {
        productService.adjustStock(dto);
        return Result.ok();
    }

    @ApiOperation("批量上架")
    @PutMapping("/batchOnSale")
    public Result<Void> batchOnSale(@RequestBody List<Long> ids) {
        productService.batchOnSale(ids);
        return Result.ok();
    }

    @ApiOperation("批量下架")
    @PutMapping("/batchOffSale")
    public Result<Void> batchOffSale(@RequestBody List<Long> ids) {
        productService.batchOffSale(ids);
        return Result.ok();
    }

    @ApiOperation("导出商品列表")
    @GetMapping("/export")
    public ResponseEntity<byte[]> export(SpuQueryDTO dto) {
        byte[] data = productService.exportProducts(dto);
        String fileName = "商品列表_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx";
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + encodedFileName + "\"; filename*=UTF-8''" + encodedFileName)
                .body(data);
    }
}
