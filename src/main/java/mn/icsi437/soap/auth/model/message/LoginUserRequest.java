package mn.icsi437.soap.auth.model.message;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

//=====================
//LoginUserRequest
//=====================
@XmlRootElement(name = "LoginUserRequest", namespace = "http://auth.soap.icsi437.mn")
@XmlAccessorType(XmlAccessType.FIELD)
public class LoginUserRequest {

 @XmlElement(required = true)
 private String username;

 @XmlElement(required = true)
 private String password;

 // Getters and Setters
 public String getUsername() { return username; }
 public void setUsername(String username) { this.username = username; }

 public String getPassword() { return password; }
 public void setPassword(String password) { this.password = password; }
}
