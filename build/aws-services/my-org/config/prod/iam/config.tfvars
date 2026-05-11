#Provider non-pci_db_prod
target_account_key = "387396275810"
#Provider non-pci_eks_prod
eks_account_key = "425610320656"
primary_region = "us-east-1"
other_region = "us-west-1"

eks_role_us-east-1 = "cross-account-offlineRes-role-us-east-1"
eks_role_us-west-1 = "cross-account-offlineRes-role-us-west-1"

dynamo_access_policy = [
  "dynamodb:BatchGetItem",
  "dynamodb:BatchWriteItem",
  "dynamodb:ConditionCheckItem",
  "dynamodb:PutItem",
  "dynamodb:DescribeTable",
  "dynamodb:DeleteItem",
  "dynamodb:GetItem",
  "dynamodb:Scan",
  "dynamodb:Query",
  "dynamodb:UpdateItem",
  "s3:GetObject",
  "s3:ListBucket",
  "s3:PutObject",
  "s3:DeleteObject"
]

dynamodb_table_name = "offlineRes"
s3_bucket_name = "offlineres-prod"
