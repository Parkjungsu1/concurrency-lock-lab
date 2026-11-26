package com.server.lock_test.controller;

import com.server.lock_test.dto.TestRequest;
import com.server.lock_test.service.TestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TestController {

    private final TestService testService;

    //락 없음
    @PostMapping("/test/1")
    public String test1(@RequestBody TestRequest request){
        testService.test1(request);
        return "test";
    }

    //비관적 락
    @PostMapping("/test/2")
    public String test2(@RequestBody TestRequest request){
        testService.test2(request);
        return "test";
    }

    //낙관적 락
    @PostMapping("/test/3")
    public String test3(@RequestBody TestRequest request){
        testService.test3(request);
        return "test";
    }
}
