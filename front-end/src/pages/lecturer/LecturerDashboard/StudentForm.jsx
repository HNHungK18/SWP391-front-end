import { Modal, Button, Form } from "react-bootstrap";
import { Formik } from "formik";
import * as Yup from "yup";

export default function StudentForm({
  show,
  onHide,
  onSubmit,
  initialData,
  allStudents = [],
}) {
  const isEdit = !!initialData;

  const StudentSchema = Yup.object().shape({
    studentIds: !isEdit
      ? Yup.string()
          .required("Please enter student IDs")
          .test(
            "valid-ids",
            "Enter comma-separated numeric IDs, e.g. 1,2,3",
            (value) => {
              if (!value) return false;
              const ids = value
                .split(",")
                .map((id) => id.trim())
                .filter((id) => id !== "");
              return ids.length > 0 && ids.every((id) => /^\d+$/.test(id));
            },
          )
      : Yup.mixed().notRequired(),

    status: isEdit ? Yup.string().required() : Yup.mixed().notRequired(),

    memberRole: isEdit ? Yup.string().required() : Yup.mixed().notRequired(),
  });

  const initialValues = {
    studentIds: "",
    status: initialData?.status || "ACTIVE",
    memberRole: initialData?.memberRole || "MEMBER",
  };

  return (
    <Modal show={show} onHide={onHide}>
      <Modal.Header closeButton>
        <Modal.Title>{isEdit ? "Edit Student" : "Add Student"}</Modal.Title>
      </Modal.Header>

      <Formik
        initialValues={initialValues}
        enableReinitialize
        validationSchema={StudentSchema}
        onSubmit={(values) => {
          if (isEdit) {
            // UPDATE MODE
            onSubmit({
              status: values.status,
              memberRole: values.memberRole,
            });
          } else {
            // ADD MODE → convert string → array number
            const ids = values.studentIds
              .split(",")
              .map((id) => Number(id.trim()))
              .filter((id) => !isNaN(id));

            onSubmit({
              studentIds: ids,
            });
          }
        }}
      >
        {({ handleSubmit, handleChange, values, errors, touched }) => (
          <Form onSubmit={handleSubmit}>
            <Modal.Body>
              {/*  ADD MODE */}
              {!isEdit && (
                <Form.Group className="mb-3">
                  <Form.Label>Student IDs (comma-separated)</Form.Label>
                  <Form.Control
                    type="text"
                    name="studentIds"
                    placeholder="e.g. 1, 2, 3"
                    value={values.studentIds}
                    onChange={handleChange}
                    isInvalid={touched.studentIds && errors.studentIds}
                  />
                  <Form.Control.Feedback type="invalid">
                    {errors.studentIds}
                  </Form.Control.Feedback>
                </Form.Group>
              )}

              {/*  EDIT MODE */}
              {isEdit && (
                <>
                  <Form.Group className="mb-3">
                    <Form.Label>Status</Form.Label>
                    <Form.Select
                      name="status"
                      value={values.status}
                      onChange={handleChange}
                    >
                      <option value="ACTIVE">ACTIVE</option>
                      <option value="INACTIVE">INACTIVE</option>
                    </Form.Select>
                  </Form.Group>

                  <Form.Group className="mb-3">
                    <Form.Label>Member Role</Form.Label>
                    <Form.Select
                      name="memberRole"
                      value={values.memberRole}
                      onChange={handleChange}
                    >
                      <option value="MEMBER">MEMBER</option>
                      <option value="LEADER">LEADER</option>
                    </Form.Select>
                  </Form.Group>
                </>
              )}
            </Modal.Body>

            <Modal.Footer>
              <Button variant="secondary" onClick={onHide}>
                Cancel
              </Button>
              <Button type="submit" variant="primary">
                {isEdit ? "Update" : "Add"}
              </Button>
            </Modal.Footer>
          </Form>
        )}
      </Formik>
    </Modal>
  );
}
