import com.cloudbees.plugins.credentials.CredentialsScope
import com.cloudbees.plugins.credentials.SystemCredentialsProvider
import com.cloudbees.plugins.credentials.domains.Domain
import com.cloudbees.plugins.credentials.impl.UsernamePasswordCredentialsImpl
import hudson.model.ParametersDefinitionProperty
import hudson.model.StringParameterDefinition
import hudson.model.User
import hudson.security.FullControlOnceLoggedInAuthorizationStrategy
import hudson.security.HudsonPrivateSecurityRealm
import hudson.util.Secret
import jenkins.model.Jenkins
import org.allurereport.jenkins.tools.AllureCommandlineInstallation
import org.jenkinsci.plugins.plaincredentials.impl.StringCredentialsImpl
import org.jenkinsci.plugins.workflow.cps.CpsFlowDefinition
import org.jenkinsci.plugins.workflow.job.WorkflowJob

def jenkins = Jenkins.get()
def realm = new HudsonPrivateSecurityRealm(false)
if (User.getById('admin', false) == null) {
    realm.createAccount('admin', System.getenv('JENKINS_PASSWORD'))
}
jenkins.setSecurityRealm(realm)

def authorization = new FullControlOnceLoggedInAuthorizationStrategy()
authorization.setAllowAnonymousRead(false)
jenkins.setAuthorizationStrategy(authorization)
jenkins.setNumExecutors(2)

def store = SystemCredentialsProvider.getInstance().getStore()
def domain = Domain.global()
def credentials = [
    new UsernamePasswordCredentialsImpl(CredentialsScope.GLOBAL, 'nexus_cred', 'Nexus', 'admin', System.getenv('NEXUS_PASSWORD')),
    new StringCredentialsImpl(CredentialsScope.GLOBAL, 'deploy_ssh', 'App host', Secret.fromString(System.getenv('DEPLOY_PASSWORD')))
]
credentials.each { entry ->
    def existing = store.getCredentials(domain).find { it.id == entry.id }
    if (existing == null) {
        store.addCredentials(domain, entry)
    } else {
        store.updateCredentials(domain, existing, entry)
    }
}

def allure = jenkins.getDescriptorByType(AllureCommandlineInstallation.DescriptorImpl)
allure.setInstallations(new AllureCommandlineInstallation('allure', '/opt/allure', []))
allure.save()

['build', 'deploy'].each { name ->
    def jobName = "lab5-${name}"
    def job = jenkins.getItem(jobName) ?: jenkins.createProject(WorkflowJob, jobName)
    def script = new File("/repo/lab5/Jenkinsfile.${name}").getText('UTF-8')
    job.setDefinition(new CpsFlowDefinition(script, true))
    if (name == 'deploy' && job.getProperty(ParametersDefinitionProperty) == null) {
        job.addProperty(new ParametersDefinitionProperty(new StringParameterDefinition('VERSION', '', 'Build number')))
    }
    job.save()
}
jenkins.save()
