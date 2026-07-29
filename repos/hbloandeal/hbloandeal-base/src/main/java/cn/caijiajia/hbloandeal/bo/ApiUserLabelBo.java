package cn.caijiajia.hbloandeal.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 判断是否为api回流用户标签配置
 *
 * @author weiguangshuai
 * @date 2023/7/10
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiUserLabelBo {
    //标签列表
    private List<String> labelList;

    //超时时间，秒
    private int timeout;

}