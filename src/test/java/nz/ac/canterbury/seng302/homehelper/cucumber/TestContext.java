package nz.ac.canterbury.seng302.homehelper.cucumber;


import io.cucumber.spring.ScenarioScope;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MvcResult;

@Component
@ScenarioScope
// This is used to share session context between step definitions in different files
public class TestContext {
    private MockHttpSession session;
    private MvcResult mvcResult;
    private Long accountId;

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

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public void clearContext() {
        this.session = null;
        this.mvcResult = null;
        this.accountId = null;
    }
}
