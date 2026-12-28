package com.campus.express.common;

/**
 * 寄件单状态常量与流转规则
 * 状态流转：已登记 → 已揽收 → 运输中 → 已签收；另有终态「已取消」
 */
public final class ExpressStatus {

    /** 已登记 */
    public static final int REGISTERED = 0;
    /** 已揽收 */
    public static final int COLLECTED = 1;
    /** 运输中 */
    public static final int TRANSPORTING = 2;
    /** 已签收 */
    public static final int SIGNED = 3;
    /** 已取消（终态） */
    public static final int CANCELLED = 4;

    private ExpressStatus() {
    }

    /** 管理端推进：仅允许按顺序推进一格（0→1→2→3） */
    public static boolean canAdvance(int from, int to) {
        return to == from + 1 && to <= SIGNED;
    }

    /** 可取消的状态：已登记 / 已揽收 / 运输中（已签收、已取消为终态） */
    public static boolean cancellable(int status) {
        return status == REGISTERED || status == COLLECTED || status == TRANSPORTING;
    }
}
