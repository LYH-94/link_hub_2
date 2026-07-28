const { createApp } = Vue;

createApp({
    data() {
        return {
            records: [],
            newRecord: {
                title: '',
                url: '',
                tag: ''
            },
            filterTag: '',
            sortDirection: 'desc',
            currentPage: 1,
            allTags: [],
            editingRecord: {
                id: null,
                title: '',
                url: '',
                tag: '',
                status_id: 0
            },
            addModalInstance: null,
            editModalInstance: null
        };
    },
    mounted() {
        this.fetchRecords();
        this.fetchAllTags();
        this.addModalInstance = new bootstrap.Modal(document.getElementById('addModal'));
        this.editModalInstance = new bootstrap.Modal(document.getElementById('editModal'));
    },
    methods: {
        async fetchRecords() {
            try {
                const params = new URLSearchParams();
                if (this.filterTag) params.append('filterTag', this.filterTag);
                params.append('sortDirection', this.sortDirection);
                params.append('page', this.currentPage.toString());

                const response = await fetch(`/linkRecord?${params.toString()}`);
                if (response.ok) {
                    this.records = await response.json();
                }
            } catch (error) {
                console.error('Failed to fetch records:', error);
            }
        },

        async fetchAllTags() {
            try {
                const response = await fetch('/tags');
                if (response.ok) {
                    const tags = await response.json();
                    this.allTags = tags.map(t => t.name);
                }
            } catch (error) {
                console.error('Failed to fetch tags:', error);
            }
        },

        async addLinkRecord() {
            try {
                let title = this.newRecord.title;
                if (!title) {
                    const metadataResponse = await fetch('/url/metadata', {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/json'
                        },
                        body: JSON.stringify({ url: this.newRecord.url })
                    });

                    if (metadataResponse.ok) {
                        const metadata = await metadataResponse.json();
                        if (metadata.title) {
                            title = metadata.title;
                        }
                    }
                }

                const record = {
                    title: title,
                    url: this.newRecord.url,
                    tag: this.newRecord.tag,
                    statusId: 0
                };

                const response = await fetch('/linkRecord', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify(record)
                });

                if (response.ok || response.status === 201) {
                    this.newRecord.title = '';
                    this.newRecord.url = '';
                    this.newRecord.tag = '';
                    this.addModalInstance.hide();
                    this.currentPage = 1;
                    this.fetchRecords();
                    this.fetchAllTags();
                }
            } catch (error) {
                console.error('Failed to add record:', error);
            }
        },

        async fetchAddMetadata() {
            if (!this.newRecord.url) return;
            try {
                const response = await fetch('/url/metadata', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ url: this.newRecord.url })
                });
                if (response.ok) {
                    const metadata = await response.json();
                    if (metadata.title && !this.newRecord.title) {
                        this.newRecord.title = metadata.title;
                    }
                }
            } catch (error) {
                console.error('Failed to fetch metadata:', error);
            }
        },

        async fetchEditMetadata() {
            if (!this.editingRecord.url) return;
            try {
                const response = await fetch('/url/metadata', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ url: this.editingRecord.url })
                });
                if (response.ok) {
                    const metadata = await response.json();
                    if (metadata.title && !this.editingRecord.title) {
                        this.editingRecord.title = metadata.title;
                    }
                }
            } catch (error) {
                console.error('Failed to fetch metadata:', error);
            }
        },

        openAddModal() {
            this.newRecord.title = '';
            this.newRecord.url = '';
            this.newRecord.tag = '';
            this.addModalInstance.show();
        },

        async deleteRecord(id) {
            if (!confirm('確定要刪除此連結嗎？')) {
                return;
            }

            try {
                const response = await fetch(`/linkRecord/${id}`, {
                    method: 'DELETE'
                });

                if (response.ok || response.status === 204) {
                    this.fetchRecords();
                    this.fetchAllTags();
                }
            } catch (error) {
                console.error('Failed to delete record:', error);
            }
        },

        editRecord(record) {
            this.editingRecord = {
                id: record.id,
                title: record.title || '',
                url: record.url,
                tag: record.tags ? record.tags.join(',') : '',
                status_id: record.statusId || 0
            };

            this.editModalInstance.show();
        },

        async updateRecord() {
            try {
                const response = await fetch(`/linkRecord/${this.editingRecord.id}`, {
                    method: 'PUT',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        title: this.editingRecord.title,
                        url: this.editingRecord.url,
                        tag: this.editingRecord.tag,
                        statusId: parseInt(this.editingRecord.status_id)
                    })
                });

                if (response.ok) {
                    this.editModalInstance.hide();
                    this.fetchRecords();
                    this.fetchAllTags();
                }
            } catch (error) {
                console.error('Failed to update record:', error);
            }
        },

        changePage(page) {
            this.currentPage = page;
            this.fetchRecords();
        },

        onFilterChange() {
            this.currentPage = 1;
            this.fetchRecords();
        },

        getTagColor(tag) {
            let hash = 0;
            for (let i = 0; i < tag.length; i++) {
                hash = tag.charCodeAt(i) + ((hash << 5) - hash);
            }
            const hue = Math.abs(hash) % 360;
            return `hsl(${hue}, 60%, 45%)`;
        },

        formatDate(dateStr) {
            if (!dateStr) return '';
            const date = new Date(dateStr);
            return date.toLocaleString('zh-TW');
        },

        getStatusClass(statusId) {
            switch (statusId) {
                case 0:
                    return 'bg-secondary';
                case 1:
                    return 'bg-warning text-dark';
                case 2:
                    return 'bg-success';
                default:
                    return 'bg-secondary';
            }
        },

        getStatusName(statusId) {
            switch (statusId) {
                case 0:
                    return '未讀';
                case 1:
                    return '閱讀中';
                case 2:
                    return '已讀';
                default:
                    return '未知';
            }
        }
    }
}).mount('#app');
