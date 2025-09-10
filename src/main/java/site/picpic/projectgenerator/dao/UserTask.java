package site.picpic.projectgenerator.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserTask {
    public static enum TASK_STATUS {
        CREATED,
        EXECUTING,
        DONE,
        ERROR
    };

    private int id;
    private String name;
    private UserTask.TASK_STATUS status;
}
