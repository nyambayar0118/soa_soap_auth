package mn.icsi437.soap.auth.model.message;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

//=====================
//LoginUserResponse
//=====================
@XmlRootElement(name = "LoginUserResponse", namespace = "http://auth.soap.icsi437.mn")
@XmlAccessorType(XmlAccessType.FIELD)
public class LoginUserResponse {

 @XmlElement(required = true)
 private String message;

 @XmlElement
 private String token;

 // Getters and Setters
 public String getMessage() { return message; }
 public void setMessage(String message) { this.message = message; }

 public String getToken() { return token; }
 public void setToken(String token) { this.token = token; }
}