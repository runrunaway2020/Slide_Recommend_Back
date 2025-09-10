package site.picpic.projectgenerator.exception;

/**
 * 使用 HashMap 创建元素时，若缺少 type 键，或 type 不存在，则抛出此异常
 *
 * @author Liming Liu
 */
public class TypeNotExistException extends Exception {
    public TypeNotExistException() {
        super();
    }

    public TypeNotExistException(String message) {
        super(message);
    }

    public TypeNotExistException(String message, Throwable cause) {
        super(message, cause);
    }

    public TypeNotExistException(Throwable cause) {
        super(cause);
    }
}
