package cn.caijiajia.fundcore.job.stopOrder;

import lombok.*;

import java.util.List;

/**
 * @author liuhai
 * @Date : 2022/8/29
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailmessageDto {
    private String bank;
    private String trigger;
    private String uid;
    private String email;
    private List<Attachments> attachments;
}
