package cn.caijiajia.fundcore.job.stopOrder;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * @author liuhai
 * @Date : 2022/8/29
 */
@Getter
@Setter
@Builder
public class Attachments {
    private String filePath;
    private String fileName;
}
