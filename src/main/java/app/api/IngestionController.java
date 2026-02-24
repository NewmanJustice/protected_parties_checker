package app.api;

import app.model.IngestionStatus;
import app.service.ProtectedAddressIndex;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ingestion")
public class IngestionController {

    private final ProtectedAddressIndex addressIndex;

    @Autowired
    public IngestionController(ProtectedAddressIndex addressIndex) {
        this.addressIndex = addressIndex;
    }

    @GetMapping("/status")
    public IngestionStatus getStatus() {
        return addressIndex.getStatus();
    }

    @GetMapping("/idf-weights")
    public Map<String, Object> getIdfWeights() {
        Map<String, Object> response = new HashMap<>();
        response.put("weights", addressIndex.getIdfWeights());
        response.put("minWeight", addressIndex.getMinWeight());
        response.put("maxWeight", addressIndex.getMaxWeight());
        return response;
    }

    @PostMapping("/reload")
    public IngestionStatus reload() {
        return addressIndex.reload();
    }
}
