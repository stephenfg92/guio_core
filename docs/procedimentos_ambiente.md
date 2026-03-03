# Procedimentos: Ambiente

1. Baixei o JDK mais recente e executei os seguintes comandos:

   ```bash
   sudo mkdir -p /usr/lib/jdk
   sudo tar -xzf jdk-23.0.2.tar.gz -C /usr/lib/jdk/
   ```

2. Configurei o `JAVA_HOME` no meu `~/.bashrc`:

   ```bash
   export JAVA_HOME=/usr/lib/jvm/jdk-23.0.2
   export PATH=$PATH:$JAVA_HOME/bin
   ```

3. Executei os seguintes comandos para finalizar a instalação:

   ```bash
   source ~/.bashrc
   sudo update-alternatives --install /usr/bin/java java /usr/lib/jdk/jdk-23.0.2/bin/java 1
   sudo update-alternatives --install /usr/bin/javac javac /usr/lib/jdk/jdk-23.0.2/bin/javac 1
   ```

4. Instalei o JBang:

   ```bash
   curl -Ls https://sh.jbang.dev | bash -s - app setup
   ```

5. Instalei o Maven. Baixei ele do site oficial e copiei o conteúdo da pasta para `/opt/maven`. Adicionei as seguintes variáveis de ambiente ao `~/.bashrc`:

   ```bash
   export M2_HOME=/opt/maven
   export PATH=${M2_HOME}/bin:${PATH}
   ```

6. Instalei o Docker:

   ```bash
   sudo apt update
   sudo apt install docker.io docker-compose
   ```

7. Adicionei o usuário local ao grupo docker, assim evitando o uso de sudo (isso não parece legal para ambientes externos, tipo produção):

   ```bash
   sudo usermod -aG docker $USER
   ```

8. Instalei o psql usando os repositórios listados em https://www.postgresql.org/download/linux/ubuntu/:

   ```bash
   sudo apt install -y postgresql-common
   sudo /usr/share/postgresql-common/pgdg/apt.postgresql.org.sh
   sudo apt install postgresql-client-17
   ```

9. Subi o Docker:

   ```bash
   sudo docker-compose -f docker-compose.yml --env-file ../env/.env.development up -d
   ```

   Se precisar parar o container:

   ```bash
   docker-compose -f docker-compose.dev.yml --env-file ../env/.env.development down
   ```

   Se precisar apagar os dados, adicione o argumento `-v`:

   ```bash
   docker-compose -f docker-compose.dev.yml --env-file ../env/.env.development down -v
   ```

   Esse comando já cria as definições iniciais do banco, de acordo com os arquivos listados no arquivo docker.

10. Criado script para iniciar o ambiente dev: agora, basta rodar o script `start-env.sh` para iniciar o ambiente.

11. As migrações do banco de dados estão na pasta `src/main/resources/db/migrations`. Para rodá-las, é necessário executar a etapa `generate-sources` do Maven. Para fazer isso no Eclipse, basta clicar com o botão direito no projeto `app`, ir ao submenu *Run as* e clicar em *Maven generate-sources*. Isso irá também gerar o código do jOOQ que permite referenciar as estruturas do banco de dados no código. Esse código fica na pasta `target/generated-sources`.

12. Flyway.

    Para ver as migrações já aplicadas:

    ```sql
    SELECT * FROM public.flyway_schema_history ORDER BY installed_rank;
    ```

    Determinada migração pode ser apagada, mas o ideal é que somente a mais recente seja modificada.

    Em alguns casos, pode ser necessário usar o comando `flyway::repair` quando o CHECKSUM do arquivo de migração não bate com aquele registrado na tabela de migrações aplicadas.

    Para executar as migrações pendentes, use `flyway::migrate`.

13. Acessar o banco:

    ```bash
    sudo docker exec -it guio_postgres psql -U usuario_teste -d Guio
    ```

    Pode ser útil indicar ao psql o schema de trabalho:

    ```sql
    SET search_path = Guio;
    ```

14. Subir scripts para o psql:

    ```bash
    sudo docker cp qualquer_script.sql guio_postgres:/tmp/script.sql
    ```

    No psql, rode:

    ```
    \i /tmp/script.sql
    ```

    Ou rode o script direto da stdin:

    ```bash
    sudo docker exec -i guio_postgres psql -U usuario_teste -d Guio -v ON_ERROR_STOP=1 < script.sql
    ```

    Flags úteis:
    - `-e`: mostra os comandos enquanto executa
    - `-v ON_ERROR_STOP=1`: para na primeira erro
    - `-a`: mostra todas as saídas

15. Backup:

    Só schema:

    ```bash
    docker exec -t guio_postgres pg_dump -U usuario_teste -d Guio --schema-only > schema.sql
    ```

    Só dados:

    ```bash
    docker exec -t guio_postgres pg_dump -U usuario_teste -d Guio --data-only > dados.sql
    ```

    Tudo:

    ```bash
    docker exec -t guio_postgres pg_dump -U usuario_teste -d Guio > backup.sql
    ```

16. Restaurar backup:

    ```bash
    # 1. Conectar no banco 'postgres' para dropar o Guio
    docker exec -i guio_postgres psql -U usuario_teste -d postgres -c "DROP DATABASE \"Guio\";"

    # 2. Criar o banco novamente (ainda conectado no postgres)
    docker exec -i guio_postgres psql -U usuario_teste -d postgres -c "CREATE DATABASE \"Guio\";"

    # 3. Restaurar o backup no banco limpo
    docker exec -i guio_postgres psql -U usuario_teste -d Guio < 27_02_26_antes_do_refactor.sql
    ```
