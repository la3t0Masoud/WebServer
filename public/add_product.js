document.getElementById('productForm').addEventListener('submit', async function(event) {
    event.preventDefault();

    const formData = new FormData();

    // Append each form field to FormData

    formData.append('uploaded_file', document.getElementById('productImage').files[0]);
    const data = {
        name: document.getElementById('productName').value,
        description: document.getElementById('productDescription').value,
        price: document.getElementById('productPrice').value
    };
    formData.append('product_data', JSON.stringify(data));

    const responseMessage = document.getElementById('responseMessage');

    try {
        const response = await fetch('/api/upload/product', {
            method: 'POST',
            body: formData,
        });

        const result = await response.json();

        if (result.status === 'success') {
            responseMessage.textContent = 'Product added successfully!';
            responseMessage.style.color = 'green';
        } else {
            responseMessage.textContent = 'Failed to add product.';
            responseMessage.style.color = 'red';
        }
    } catch (error) {
        responseMessage.textContent = 'An error occurred.';
        responseMessage.style.color = 'red';
    }
});
