package site.picpic.projectgenerator.exception;

/**
 * 通过 HashMap 创建元素时，若缺少关键的 key，则抛出此异常
 *
 * @author Liming Liu
 */
public class ParamException extends Exception {
    public ParamException() {
        super();
    }

    public ParamException(String message) {
        super(message);
    }

    public ParamException(String message, Throwable cause) {
        super(message, cause);
    }

    public ParamException(Throwable cause) {
        super(cause);
    }
}
