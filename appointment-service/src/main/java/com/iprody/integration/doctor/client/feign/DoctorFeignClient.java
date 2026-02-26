package com.iprody.integration.doctor.client.feign;

import com.iprody.integration.doctor.dto.request.ReserveRequest;
import com.iprody.integration.doctor.dto.response.ReserveResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "doctor-service", url = "${integration.doctor-service.base-url}")
public interface DoctorFeignClient {

    @PostMapping(value = "/{doctorId}/reserve")
    ReserveResponse reserveTime(@RequestHeader("X-Idempotency-Key") String idempotencyKey,
                                @PathVariable("doctorId") Long doctorId,
                                @RequestBody ReserveRequest req);
}