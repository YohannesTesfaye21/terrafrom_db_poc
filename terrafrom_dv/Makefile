.PHONY: up bootstrap init plan apply output down reset-localstack check

AWS_ENV = AWS_ACCESS_KEY_ID=test AWS_SECRET_ACCESS_KEY=test AWS_DEFAULT_REGION=us-east-1 AWS_ENDPOINT_URL=http://localhost:4566
TF_STATE_BUCKET = terrafrom-dv-tfstate
TF_LOCK_TABLE = terrafrom-dv-tf-locks

up: bootstrap
	@echo "Dev stack is ready."
	@echo "  Postgres   : localhost:15432 (user postgres / changeme)"
	@echo "  LocalStack : http://localhost:4566"

bootstrap:
	docker compose up -d
	@$(MAKE) wait-for-services
	@$(MAKE) bootstrap-localstack

wait-for-services:
	@echo "Waiting for Postgres and LocalStack..."
	@for i in 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15; do \
		docker compose ps postgres --format json 2>/dev/null | grep -q '"Health":"healthy"' && \
		curl -sf http://localhost:4566/_localstack/health >/dev/null && break; \
		sleep 2; \
	done

bootstrap-localstack:
	@echo "Bootstrapping LocalStack S3 + DynamoDB..."
	@$(AWS_ENV) aws --endpoint-url=http://localhost:4566 s3api head-bucket --bucket $(TF_STATE_BUCKET) >/dev/null 2>&1 || \
		$(AWS_ENV) aws --endpoint-url=http://localhost:4566 s3api create-bucket --bucket $(TF_STATE_BUCKET) --region us-east-1
	@$(AWS_ENV) aws --endpoint-url=http://localhost:4566 dynamodb describe-table --table-name $(TF_LOCK_TABLE) >/dev/null 2>&1 || \
		($(AWS_ENV) aws --endpoint-url=http://localhost:4566 dynamodb create-table \
			--table-name $(TF_LOCK_TABLE) \
			--attribute-definitions AttributeName=LockID,AttributeType=S \
			--key-schema AttributeName=LockID,KeyType=HASH \
			--billing-mode PAY_PER_REQUEST \
			--region us-east-1 && \
		$(AWS_ENV) aws --endpoint-url=http://localhost:4566 dynamodb wait table-exists --table-name $(TF_LOCK_TABLE) --region us-east-1)
	@echo "  S3 state bucket : s3://$(TF_STATE_BUCKET)"
	@echo "  DynamoDB locks  : $(TF_LOCK_TABLE)"

init:
	cd terraform/dev && $(AWS_ENV) terraform init -migrate-state

plan:
	cd terraform/dev && $(AWS_ENV) terraform plan

apply:
	cd terraform/dev && $(AWS_ENV) terraform apply

output:
	cd terraform/dev && $(AWS_ENV) terraform output -json tenant_registry_hints

check:
	cd terraform/dev && terraform fmt -check -recursive ../..
	cd terraform/dev && terraform init -backend=false
	cd terraform/dev && terraform validate

down:
	docker compose down

reset-localstack:
	docker compose stop localstack
	docker volume rm terrafrom_dv_localstack_data 2>/dev/null || true
	docker compose up -d localstack
	@$(MAKE) bootstrap-localstack
