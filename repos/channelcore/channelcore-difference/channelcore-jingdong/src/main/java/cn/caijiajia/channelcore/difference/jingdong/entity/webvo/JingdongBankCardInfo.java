package cn.caijiajia.channelcore.difference.jingdong.entity.webvo;

import lombok.*;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongBankCardInfo {
    @NotBlank
    private String bankNo;
    @NotBlank
    private String bankName;
    @NotBlank
    private String certificateType;
    @NotBlank
    private String certificateNo;
    @NotBlank
    private String userTel;
    @NotBlank
    private String username;
    @NotBlank
    private String cardNo;
    private String agreementNo;
}