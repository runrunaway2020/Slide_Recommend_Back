package site.picpic.projectgenerator.dao;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Slf4j
class PwasConfigTest {
    @Autowired
    private PwasConfig pwasConfig;

    @Test
    void test1() {
        log.info(pwasConfig.getBaseUrl());
        log.info(pwasConfig.toString());

//        PwasConfigTest pwasConfigTest = new PwasConfigTest();
//        log.info(pwasConfigTest.pwasConfig.toString());
    }
}