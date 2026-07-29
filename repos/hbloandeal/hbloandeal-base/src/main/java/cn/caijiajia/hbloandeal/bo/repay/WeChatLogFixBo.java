package cn.caijiajia.hbloandeal.bo.repay;

import lombok.*;

import java.util.List;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.bo.repay
 * @date:2020/7/27
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WeChatLogFixBo {

    private String bizSerial;

    private List<String> dateList;
}
