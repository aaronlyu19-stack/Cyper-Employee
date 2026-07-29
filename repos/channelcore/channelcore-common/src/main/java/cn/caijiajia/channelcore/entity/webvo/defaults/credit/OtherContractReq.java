package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OtherContractReq {

    private String name;

    private String phone;

    public static OtherContractReq create(String name,String phone){
        return OtherContractReq.builder()
                .name(name)
                .phone(phone)
                .build();
    }
}
