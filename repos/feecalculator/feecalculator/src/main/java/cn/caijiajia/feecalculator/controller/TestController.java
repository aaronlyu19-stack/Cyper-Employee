package cn.caijiajia.feecalculator.controller;

import cn.caijiajia.feecalculator.job.VerifyTrialJob;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!prod")
@RequestMapping("/test")
public class TestController {

    @Autowired
    private VerifyTrialJob verifyTrialJob;

    @PostMapping("/verifyTrial")
    public void verifyTrial(@RequestBody String externalData){
        verifyTrialJob.execute(externalData);
    }

    @GetMapping("/testTextBlock")
    public String test() {
        return """
                JDK 17 run success.""";
    }


}
