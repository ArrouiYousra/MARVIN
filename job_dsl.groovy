// ----- Dossier Tools -----
folder('Tools') {
    description('Folder for miscellaneous tools.')
}

// ----- Job Tools/clone-repository -----
job('Tools/clone-repository') {
    description('Clone a Git repository into the workspace.')

    parameters {
        stringParam('GIT_REPOSITORY_URL', '',
            'Git URL of the repository to clone')
    }

    wrappers {
        // pre-build workspace cleanup
        preBuildCleanup()
    }

    steps {
        // un seul shell step pour faire le clone
        shell('git clone "$GIT_REPOSITORY_URL"')
    }
}

// ----- Job Tools/SEED -----
// Ce job ne crée rien tout seul au démarrage : il relance ce fichier
// job_dsl.groovy quand on le build, avec les paramètres fournis.
job('Tools/SEED') {
    description('Seed job that generates CI jobs for GitHub repositories.')

    parameters {
        stringParam(
            'GITHUB_NAME',
            '',
            'GitHub repository owner/repo_name (e.g.: "EpitechIT31000/chocolatine")'
        )
        stringParam(
            'DISPLAY_NAME',
            '',
            'Display name for the job'
        )
    }

    steps {
        dsl {
            // on ré-exécute ce même fichier pour créer/mettre à jour les jobs
            external('job_dsl.groovy')
            removeAction('DELETE')     // supprime les jobs non décrits si besoin
            ignoreExisting(false)      // met à jour les jobs existants
        }
    }
}

// ----- Jobs créés par le SEED -----
// Quand le job Tools/SEED est exécuté avec des paramètres,
// le plugin Job DSL injecte ces valeurs dans le binding Groovy.

def githubName = binding.variables.get('GITHUB_NAME')
def displayName = binding.variables.get('DISPLAY_NAME')

// Si les paramètres sont définis, on crée le job correspondant à la racine.
if (githubName && displayName) {
    job(displayName) {
        description("CI job for GitHub repository ${githubName}")

        // Configure à la fois le GitHub project et le SCM Git
        scm {
            github(githubName, '*/main')
        }

        // SCM poll toutes les minutes + déclenchement manuel possible
        triggers {
            scm('* * * * *')
        }

        // nettoyage du workspace avant chaque build
        wrappers {
            preBuildCleanup()
        }

        // Pas de paramètres sur ce job (comme demandé)

        // Steps : 4 commandes shell séparées
        steps {
            shell('make fclean')
            shell('make')
            shell('make tests_run')
            shell('make clean')
        }
    }
}