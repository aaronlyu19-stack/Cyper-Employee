package cn.caijiajia.lendengine.base;

public class LeThreadLocal {
    private static final ThreadLocal<Boolean> stageValidate = new ThreadLocal<>();

    public static boolean isStageValidate() {
        boolean b = false;
        if (stageValidate.get() != null) {
            b = stageValidate.get();
        }
        return b;
    }

    public static void setStageValidate(boolean v) {
        stageValidate.set(v);
    }

    public static void removeStageValidate() {
        stageValidate.remove();
    }

}
