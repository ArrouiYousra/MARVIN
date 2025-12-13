folder('Tools') {
    description('Folder for miscellaneous tools.')
}

job('Tools/clone-repository') {
    disabled(false)
    description('Clone a Git repository into the workspace.')

    parameters {
        stringParam('GIT_REPOSITORY_URL', '',
            'Git URL of the repository to clone')
    }

    wrappers {
        preBuildCleanup()
    }

    steps {
        shell('git clone "$GIT_REPOSITORY_URL"')
    }
}

job('Tools/SEED') {
    disabled(false)
    description('Seed job that generates CI jobs for GitHub repositories.')

    parameters {
        stringParam('GITHUB_NAME', '',
            'GitHub repository owner/repo_name (e.g.: "EpitechIT31000/chocolatine")')
        stringParam('DISPLAY_NAME', '',
            'Display name for the job')
    }

    steps {
        dsl {
            scriptText(new File('/var/jenkins_home/job_dsl.groovy').getText('UTF-8'))
            removeAction('DELETE')
            ignoreExisting(false)
        }
    }
}


def githubName = binding.variables.get('GITHUB_NAME')
def displayName = binding.variables.get('DISPLAY_NAME')

if (githubName && displayName) {
    job(displayName) {
        disabled(false)
        description("CI job for GitHub repository ${githubName}")

        properties {
            githubProjectUrl("https://github.com/${githubName}")
        }

        scm {
            github(githubName, '*/main')
        }

        triggers {
            scm('H/1 * * * *')
        }

        wrappers {
            preBuildCleanup()
        }

        steps {
            shell('make fclean')
            shell('make')
            shell('make tests_run')
            shell('make clean')
        }
    }
}