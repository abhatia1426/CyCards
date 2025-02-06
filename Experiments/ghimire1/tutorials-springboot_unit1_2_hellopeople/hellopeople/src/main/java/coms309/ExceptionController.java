package coms309;


import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

@RestController
public class ExceptionController {

    @RequestMapping(method = RequestMethod.GET, path = "/oops")
    public ResponseEntity<String> triggerException() {
        try {
            throw new RuntimeException("Check to see what happens when an exception is thrown");
        } catch (RuntimeException e) {
            return new ResponseEntity<>("Exception caught: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}