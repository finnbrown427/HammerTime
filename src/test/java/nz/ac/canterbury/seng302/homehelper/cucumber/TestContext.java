package nz.ac.canterbury.seng302.homehelper.cucumber;


import io.cucumber.spring.ScenarioScope;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MvcResult;

@Component
@ScenarioScope
// This is used to share session context between step defintions in different files
public class TestContext {
    private MockHttpSession session;
    private MvcResult mvcResult;

    public MockHttpSession getSession() {
        return session;
    }

    public void setSession(MockHttpSession session) {
        this.session = session;
    }

    public MvcResult getMvcResult() {
        return mvcResult;
    }

    public void setMvcResult(MvcResult mvcResult) {
        this.mvcResult = mvcResult;
    }

    public void clearContext() {
        this.session = null;
        this.mvcResult = null;
    }
}
