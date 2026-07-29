package cn.caijiajia.hbloandeal.common.enums;



public enum LendExitEnum {

    VIP_TIE_IN("会员借款搭售");

    private String description;

    LendExitEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return this.description;
    }

}
