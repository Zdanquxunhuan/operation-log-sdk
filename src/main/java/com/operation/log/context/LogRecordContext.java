package com.operation.log.context;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

/**
  角色：跨方法的“传送带” (ThreadLocal Stack)
  痛点：方法 A 调用 方法 B，A 和 B 都有日志。B 执行完通过 ThreadLocal.remove() 清理了上下文，结果 A 回来执行时发现自己的变量也没了。
  作用： 它内部维护了一个 Stack<Map<String, Object>>。
  入栈：A 方法进栈 -> B 方法进栈。
  存变量：B 存的变量只在栈顶的 Map 里。
  出栈：B 执行完，弹栈（销毁 B 的变量）。此时栈顶变成了 A 的 Map，A 继续安全执行。
  价值：完美解决了方法嵌套调用时的变量污染和丢失问题。
 */
public class LogRecordContext {
    private static final ThreadLocal<Stack<Map<String, Object>>> VARIABLE_MAP_STACK = ThreadLocal.withInitial(Stack::new);

    public static void putVariable(String name, Object value) {
        if (VARIABLE_MAP_STACK.get().isEmpty()) {
            VARIABLE_MAP_STACK.get().push(new HashMap<>());
        }
        VARIABLE_MAP_STACK.get().peek().put(name, value);
    }

    public static Map<String, Object> getVariables() {
        if (VARIABLE_MAP_STACK.get().isEmpty()) {
            return new HashMap<>();
        }
        return VARIABLE_MAP_STACK.get().peek();
    }

    public static void putEmptySpan() {
        VARIABLE_MAP_STACK.get().push(new HashMap<>());
    }

    public static void clear() {
        Stack<Map<String, Object>> stack = VARIABLE_MAP_STACK.get();
        if (!stack.isEmpty()) {
            stack.pop();
        }
        if (stack.isEmpty()) {
            VARIABLE_MAP_STACK.remove();
        }
    }
}
