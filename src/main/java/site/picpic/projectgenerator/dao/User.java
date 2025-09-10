package site.picpic.projectgenerator.dao;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.ArrayList;

@Data
@AllArgsConstructor
/**
 * 用户的封装类
 */
public class User {
    private int id;
    private ArrayList<Integer> rootNodes;
    private ArrayList<UserTask> userTasks;


}
