package com.example.mansclothes.endpoint;

import com.example.mansclothes.Cache.DiaChiCache;
import com.example.mansclothes.GHNService.DiaChiApi;
import com.example.mansclothes.GHNService.Request.PhiVanChuyenRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
@RestController
@RequestMapping("/all/dia-chi")
public class DiaChiController {


    @GetMapping("/get-tinh-thanh")
    public ResponseEntity<?> getThanhPho() throws Exception {
        DiaChiApi.callGetTinhThanhAPI();
        HashMap<String, Object> result = new HashMap<>();
        result.put("result", DiaChiCache.hashMapTinhThanh);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/get-quan-huyen/{idThanhPho}")
    public ResponseEntity<?> getQuanHuyen(@PathVariable("idThanhPho") Integer id) {
        try {
            HashMap<String, Object> result = new HashMap<>();
            result.put("result", DiaChiApi.callGetQuanHuyenAPI(id));
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/get-phuong-xa/{idQuanHuyen}")
    public ResponseEntity<?> getPhuongXa(@PathVariable("idQuanHuyen") Integer id) {
        try {
            HashMap<String, Object> result = new HashMap<>();
            result.put("result", DiaChiApi.callGetPhuongXaAPI(id));
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @PostMapping("/tinh-phi-van-chuyen")
    public ResponseEntity<?> getPhiVanChuyen(@RequestBody PhiVanChuyenRequest phiVanChuyenRequest) {
        try {
            Integer fee = DiaChiApi.getFee(phiVanChuyenRequest);
            HashMap<String, Integer> result = new HashMap<>();
            result.put("result",fee);
            return ResponseEntity.status(HttpStatus.OK).body(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
