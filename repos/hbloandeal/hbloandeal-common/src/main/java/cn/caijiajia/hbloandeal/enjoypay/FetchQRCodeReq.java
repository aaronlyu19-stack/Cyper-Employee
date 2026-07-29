package cn.caijiajia.hbloandeal.enjoypay;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FetchQRCodeReq {

    private String accountType;

    private String deviceId;

    private String longitude;

    private String latitude;

}
