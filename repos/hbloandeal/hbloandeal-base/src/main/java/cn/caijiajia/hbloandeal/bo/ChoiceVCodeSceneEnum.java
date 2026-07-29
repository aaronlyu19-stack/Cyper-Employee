package cn.caijiajia.hbloandeal.bo;

public enum ChoiceVCodeSceneEnum {

    BX_SCENE("百信发动码场景"),
    WE_SCENE("微众发动码场景"),
    DOUBLE_SCENE("两种账号都发动码场景");


    private String description;

    ChoiceVCodeSceneEnum(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
