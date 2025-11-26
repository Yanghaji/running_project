package running_project.common;

import java.util.Scanner;

import running_project.DTO.UserDTO;

public interface ControllerInterface {
	public abstract boolean execute(Scanner sc, UserDTO user);

	
}
