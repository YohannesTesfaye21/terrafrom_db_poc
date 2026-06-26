terraform {
  # Configure remote state before first apply in production.
  #
  # backend "s3" {
  #   bucket         = "your-terraform-state-bucket"
  #   key            = "terrafrom_dv/prod/terraform.tfstate"
  #   region         = "us-east-1"
  #   dynamodb_table = "terraform-locks"
  #   encrypt        = true
  # }

  backend "local" {
    path = "terraform.tfstate"
  }
}
