package smartbiz.chat;

import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import smartbiz.inventory.dto.InventoryResponse;
import smartbiz.inventory.service.InventoryService;
import smartbiz.product.dto.ProductResponse;
import smartbiz.product.service.ProductService;

@Component
public class StaffTools {

    private final ProductService products;
    private final InventoryService inventory;

    public StaffTools(ProductService products, InventoryService inventory) {
        this.products = products;
        this.inventory = inventory;
    }

    @Tool(description = "Search active products by name or SKU. Returns price and tax. Max 20 results.")
    public List<ProductResponse> searchProducts(@ToolParam(description = "Name or SKU") String search) {
        return products.getAllProducts(0, 20, search, null, "name", "asc", false).getContent();
    }

    @Tool(description = "Stock quantity of products matching a name or SKU. Max 20 results.")
    public List<InventoryResponse> stockLevels(@ToolParam(description = "Name or SKU") String search) {
        return inventory.getInventory(search, PageRequest.of(0, 20)).getContent();
    }

    @Tool(description = "Products at or below their reorder level")
    public List<InventoryResponse> lowStock() {
        return inventory.getLowStock();
    }
}