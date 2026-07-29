package cn.caijiajia.fundcore.test;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ResourceUtils;

import java.io.*;
import java.util.List;
import java.util.Scanner;

import static cn.caijiajia.fundcore.constant.CommonConstant.LINE_SEPERATOR;
import static java.util.stream.Collectors.toList;

/**
 * @Author wangjingyuan
 * @Date 2020/8/26 4:41 下午
 * @Version 1.0
 **/
@Slf4j
public class FileAnalysisTest {


    public static void main(String[] args) {
        int i = 0;
        try (FileInputStream fileInputStream = new FileInputStream(
                 ResourceUtils.getFile("classpath:heshuyuan_hxb_log.csv")
//                ResourceUtils.getFile("classpath:another.csv")
        );
             Scanner scanner = new Scanner(fileInputStream);
             FileOutputStream outputStream = new FileOutputStream("1.txt");
             BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream))) {
            while (scanner.hasNext()) {
                i++;
                try {
                    String line = scanner.nextLine();
                    while (line.startsWith(",")) {
                        line = line.substring(1);
                    }
                    line = line.substring(line.indexOf("[HttpIn]:") + 9, line.length() - 1).trim();
                    line = line.replaceAll("\\\"\"", "\\\"");
//                line = line.replaceAll("\"\"", "\"");
//                    log.info("{}", line);
                    JSONObject jsonObject = JSONObject.parseObject(line);
                    String requestBody = jsonObject.getString("requestBody");
//                    log.info("requestBody:{}", requestBody);
//                    writer.write(requestBody);
                    try {
                        IncomeNotify notify = JSONObject.parseObject(requestBody, IncomeNotify.class);
                        String stageOrderNo = notify.getStageOrderNo();
                        if (stageOrderNo.contains("***")) {
//                            writer.write(requestBody);
//                            writer.write(LINE_SEPERATOR);
                        }
                        List<Integer> stageNos = notify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(toList());
                        Integer bankAmount = notify.getBankAmount();
                        Integer shuheAmount = notify.getShuheAmount();
                        writer.write(stageOrderNo + "|" + JSONObject.toJSONString(stageNos) + "|bankAmount:" + bankAmount
                                + "|shuheAmount:" + shuheAmount);
                        writer.write(LINE_SEPERATOR);
                    } catch (Exception e) {
                        log.info("错误line：{}", i);
                    }
//                    writer.write(LINE_SEPERATOR);
                    writer.flush();
                } catch (Exception e) {
                    log.warn("错误行{}", i);
                }
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
